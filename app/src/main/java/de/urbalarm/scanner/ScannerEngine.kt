package de.urbalarm.scanner

import android.graphics.Rect
import androidx.camera.core.Camera
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import de.urbalarm.scanner.liveness.LivenessSample
import de.urbalarm.scanner.liveness.LumaPatch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicReference

// Verbindet Kamerabilder, QR-Erkennung und die Messung mit und ohne Taschenlampe.
// Ablauf: Code erkannt -> Listener fragt nach -> Belichtung einfrieren -> Bilder ohne Lampe ->
// Lampe an -> Bilder mit Lampe -> Lampe aus -> Ergebnis an den Listener.
class ScannerEngine(
    private val scope: CoroutineScope,
    private val listener: ScannerListener,
) : ImageAnalysis.Analyzer {

    private sealed interface State {
        data object Detecting : State
        data class Probing(val region: Rect) : State
        data object Paused : State
    }

    private val state = AtomicReference<State>(State.Detecting)
    private val patches = Channel<LumaPatch>(Channel.CONFLATED)
    private val decoder = QrFrameDecoder()

    // Wiederverwendeter Puffer für die Helligkeitsebene, damit nicht jedes Bild neu alloziert
    private var luminance = ByteArray(0)

    private var camera: Camera? = null
    private var probeJob: Job? = null
    private var lastIgnored: Pair<String, Long>? = null

    fun attach(camera: Camera) {
        this.camera = camera
    }

    fun detach() {
        probeJob?.cancel()
        camera?.cameraControl?.enableTorch(false)
        camera = null
    }

    override fun analyze(image: ImageProxy) {
        when (val current = state.get()) {
            State.Paused -> image.close()
            is State.Probing -> {
                LumaExtractor.extract(image, current.region)?.let { patches.trySend(it) }
                image.close()
            }
            State.Detecting -> detect(image)
        }
    }

    // Die Erkennung läuft direkt auf dem Analyse-Thread. Das Rohbild wird nicht gedreht: QR-Codes
    // werden in jeder Lage erkannt, und die Koordinaten passen so direkt zum Rohbild, aus dem
    // später die Helligkeit gelesen wird.
    private fun detect(image: ImageProxy) {
        val decoded = try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            val size = plane.rowStride * image.height
            if (luminance.size != size) luminance = ByteArray(size)
            buffer.rewind()
            // Die letzte Zeile kann kürzer sein als rowStride, der Rest bleibt dann ungenutzt
            buffer.get(luminance, 0, minOf(buffer.remaining(), size))
            decoder.decode(luminance, image.width, image.height, plane.rowStride)
        } finally {
            image.close()
        }
        decoded?.let { handleCode(it.text, Rect(it.region.left, it.region.top, it.region.right, it.region.bottom)) }
    }

    private fun handleCode(raw: String, region: Rect) {
        if (state.get() != State.Detecting || isRecentlyIgnored(raw)) return

        when (listener.onCodeDetected(raw)) {
            ProbeDecision.Ignore -> lastIgnored = raw to System.currentTimeMillis()
            ProbeDecision.Probe -> startProbe(raw, region)
        }
    }

    private fun isRecentlyIgnored(raw: String): Boolean {
        val (lastRaw, at) = lastIgnored ?: return false
        return lastRaw == raw && System.currentTimeMillis() - at < IGNORE_REPEAT_MS
    }

    private fun startProbe(raw: String, region: Rect) {
        val activeCamera = camera ?: return
        state.set(State.Probing(region))
        listener.onProbeStarted(raw)
        probeJob = scope.launch {
            val sample = if (activeCamera.cameraInfo.hasFlashUnit()) measure(activeCamera) else null
            state.set(State.Paused)
            listener.onProbeFinished(raw, sample)
            delay(RESUME_DELAY_MS)
            state.set(State.Detecting)
        }
    }

    private suspend fun measure(camera: Camera): LivenessSample? {
        val exposure = ExposureLock(camera.cameraControl)
        return try {
            exposure.lock()
            delay(SETTLE_MS)
            val off = nextFreshPatch() ?: return null

            camera.cameraControl.enableTorch(true).awaitResult()
            delay(TORCH_SETTLE_MS)
            val on = nextFreshPatch() ?: return null

            LivenessSample(torchOff = off, torchOn = on)
        } finally {
            runCatching { camera.cameraControl.enableTorch(false).awaitResult() }
            runCatching { exposure.unlock() }
        }
    }

    // Verwirft ältere Bilder aus dem Puffer und wartet auf ein neues
    private suspend fun nextFreshPatch(): LumaPatch? {
        patches.tryReceive()
        return withTimeoutOrNull(FRAME_TIMEOUT_MS) { patches.receive() }
    }

    private companion object {
        const val SETTLE_MS = 250L
        const val TORCH_SETTLE_MS = 450L
        const val FRAME_TIMEOUT_MS = 1_500L
        const val RESUME_DELAY_MS = 2_500L
        const val IGNORE_REPEAT_MS = 3_000L
    }
}
