package de.urbalarm.alarm

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

// Zugriff auf die Alarmtöne des Systems.
class AlarmSounds @Inject constructor(@ApplicationContext private val context: Context) {

    fun defaultUri(): Uri? = RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_ALARM)
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

    // null, wenn der Ton nicht mehr existiert oder nicht lesbar ist
    fun title(uri: String?): String? {
        val resolved = uri?.let(Uri::parse) ?: defaultUri() ?: return null
        return runCatching { RingtoneManager.getRingtone(context, resolved)?.getTitle(context) }.getOrNull()
    }
}
