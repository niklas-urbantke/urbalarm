package de.urbalarm.scanner

import android.graphics.Rect
import androidx.camera.core.ImageProxy
import de.urbalarm.scanner.liveness.LumaPatch
import kotlin.math.max

// Schneidet den Bereich des QR-Codes aus der Helligkeitsebene (Y) eines Kamerabilds aus und
// verkleinert ihn dabei, damit die Auswertung schnell bleibt.
internal object LumaExtractor {

    private const val MAX_SIDE = 96

    fun extract(image: ImageProxy, region: Rect): LumaPatch? {
        val bounds = Rect(region)
        if (!bounds.intersect(0, 0, image.width, image.height) || bounds.width() < 2 || bounds.height() < 2) return null

        val plane = image.planes[0]
        val buffer = plane.buffer
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride

        val step = max(1, max(bounds.width(), bounds.height()) / MAX_SIDE)
        val width = bounds.width() / step
        val height = bounds.height() / step
        if (width < 2 || height < 2) return null

        val values = IntArray(width * height)
        for (y in 0 until height) {
            val row = (bounds.top + y * step) * rowStride
            for (x in 0 until width) {
                val index = row + (bounds.left + x * step) * pixelStride
                values[y * width + x] = buffer.get(index).toInt() and 0xFF
            }
        }
        return LumaPatch(width, height, values)
    }
}
