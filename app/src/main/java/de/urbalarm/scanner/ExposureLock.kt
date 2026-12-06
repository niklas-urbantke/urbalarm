package de.urbalarm.scanner

import android.hardware.camera2.CaptureRequest
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.camera2.interop.applyCamera2Interop
import androidx.camera.core.CameraControl

// Friert Belichtung und Weißabgleich ein. Sonst würde die Automatik das Licht der Lampe sofort
// wieder ausgleichen und der Vergleich mit und ohne Lampe wäre wertlos.
@OptIn(ExperimentalCamera2Interop::class)
internal class ExposureLock(private val cameraControl: CameraControl) {

    suspend fun lock() = apply(locked = true)

    suspend fun unlock() = apply(locked = false)

    private suspend fun apply(locked: Boolean) {
        cameraControl.applyCamera2Interop {
            setCaptureRequestOption(CaptureRequest.CONTROL_AE_LOCK, locked)
            setCaptureRequestOption(CaptureRequest.CONTROL_AWB_LOCK, locked)
        }
    }
}
