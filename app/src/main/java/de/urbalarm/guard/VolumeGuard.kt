package de.urbalarm.guard

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.alarm.AudioController
import javax.inject.Inject
import javax.inject.Singleton

// Setzt die Alarmlautstärke sofort zurück, wenn sie während des Klingelns verändert wird,
// egal ob über Tasten, Schnelleinstellungen oder eine andere App.
@Singleton
class VolumeGuard @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audio: AudioController,
) {

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = audio.forceMaxVolume()
    }
    private var registered = false

    fun start() {
        if (registered) return
        context.contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, observer)
        registered = true
    }

    fun stop() {
        if (!registered) return
        context.contentResolver.unregisterContentObserver(observer)
        registered = false
    }
}
