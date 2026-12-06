package de.urbalarm.alarm

import android.content.Context
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VibrationController @Inject constructor(@ApplicationContext context: Context) {

    private val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator

    fun start() {
        val effect = VibrationEffect.createWaveform(PATTERN, REPEAT_FROM_START)
        vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
    }

    fun stop() = vibrator.cancel()

    private companion object {
        // Pause, Vibration, Pause, Vibration in Millisekunden
        val PATTERN = longArrayOf(0, 800, 400, 800)
        const val REPEAT_FROM_START = 0
    }
}
