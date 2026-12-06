package de.urbalarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.di.ApplicationScope
import de.urbalarm.ui.ringing.RingingActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

// Wird vom AlarmManager zur Weckzeit ausgelöst und startet den Weckvorgang.
@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var scheduleSync: AlarmScheduleSync
    @Inject lateinit var controller: RingingController
    @Inject @ApplicationScope lateinit var scope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE) return
        val isTrial = intent.getBooleanExtra(EXTRA_TRIAL, false)
        val alarmId = if (isTrial) RingingController.TRIAL_ALARM_ID else intent.getLongExtra(EXTRA_ALARM_ID, -1L)

        val pending = goAsync()
        scope.launch {
            try {
                val started = controller.startRun(alarmId, isTrial)
                Log.i(LOG_TAG, "Alarm $alarmId fällig, Weckvorgang gestartet: $started")
                if (started) openRingingScreen(context)
                // Wiederholende Alarme gleich für den nächsten Termin eintragen
                scheduleSync.resyncNow()
            } finally {
                pending.finish()
            }
        }
    }

    // Die Vollbild-Benachrichtigung öffnet den Bildschirm bei gesperrtem Gerät. Ist das Gerät
    // entsperrt, zeigt Android nur ein Banner, deshalb zusätzlich der direkte Start.
    private fun openRingingScreen(context: Context) {
        runCatching { context.startActivity(RingingActivity.intent(context)) }
            .onFailure { Log.w(LOG_TAG, "Klingel-Bildschirm konnte nicht direkt geöffnet werden", it) }
    }

    companion object {
        const val ACTION_FIRE = "de.urbalarm.action.FIRE_ALARM"
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_TRIAL = "trial"
        private const val LOG_TAG = "urbalarm.alarm"
    }
}
