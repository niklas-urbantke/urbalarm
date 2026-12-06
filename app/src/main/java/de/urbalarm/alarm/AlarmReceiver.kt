package de.urbalarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

// Wird vom AlarmManager zur Weckzeit ausgelöst.
@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var scheduleSync: AlarmScheduleSync
    @Inject @ApplicationScope lateinit var scope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE) return
        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        Log.i(LOG_TAG, "Alarm $alarmId fällig")

        // Wiederholende Alarme gleich für den nächsten Termin eintragen
        val pending = goAsync()
        scope.launch {
            try {
                scheduleSync.resyncNow()
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_FIRE = "de.urbalarm.action.FIRE_ALARM"
        const val EXTRA_ALARM_ID = "alarm_id"
        private const val LOG_TAG = "urbalarm.alarm"
    }
}
