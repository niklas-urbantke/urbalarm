package de.urbalarm.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

// Spielt den Alarmton in Schleife, immer über den eingebauten Lautsprecher und mit voller
// Alarmlautstärke. Über USAGE_ALARM geht der Ton auch bei "Nicht stören" durch.
@Singleton
class AudioController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sounds: AlarmSounds,
) {

    private val audioManager = context.getSystemService(AudioManager::class.java)
    private var player: MediaPlayer? = null
    private var previousVolume: Int? = null

    @Synchronized
    fun start(soundUri: String?) {
        if (player != null) return
        forceMaxVolume()
        val uri = soundUri?.let(Uri::parse) ?: sounds.defaultUri() ?: return
        player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            setDataSource(context, uri)
            isLooping = true
            builtInSpeaker()?.let { setPreferredDevice(it) }
            prepare()
            start()
        }
    }

    @Synchronized
    fun stop() {
        player?.run {
            runCatching { stop() }
            release()
        }
        player = null
        previousVolume?.let { audioManager.setStreamVolume(AudioManager.STREAM_ALARM, it, 0) }
        previousVolume = null
    }

    // Wird auch von außen aufgerufen, wenn jemand während des Klingelns leiser stellt
    fun forceMaxVolume() {
        if (previousVolume == null) previousVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        audioManager.setStreamVolume(AudioManager.STREAM_ALARM, max, 0)
    }

    // Verhindert, dass der Ton auf Kopfhörer oder eine Bluetooth-Box ausweicht
    private fun builtInSpeaker(): AudioDeviceInfo? =
        audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
}
