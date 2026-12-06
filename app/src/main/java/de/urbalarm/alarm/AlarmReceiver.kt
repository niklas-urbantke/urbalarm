package de.urbalarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.di.ApplicationScope
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.RunPreferences
import de.urbalarm.domain.schedule.WatchdogPolicy
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.domain.usecase.MorningRecorder
import de.urbalarm.location.LocationGate
import de.urbalarm.ui.ringing.RingingActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

// Wird vom AlarmManager zur Weckzeit ausgelöst und startet den Weckvorgang.
@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var scheduleSync: AlarmScheduleSync
    @Inject lateinit var controller: RingingController
    @Inject lateinit var runPreferences: RunPreferences
    @Inject lateinit var alarms: AlarmRepository
    @Inject lateinit var locationGate: LocationGate
    @Inject lateinit var time: TimeSource
    @Inject lateinit var recorder: MorningRecorder
    @Inject @ApplicationScope lateinit var scope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_FIRE -> onFire(context, intent)
            ACTION_WATCHDOG -> onWatchdog(context, intent)
        }
    }

    private fun onWatchdog(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        val expectedAt = intent.getLongExtra(EXTRA_EXPECTED_AT, 0L)
        val pending = goAsync()
        scope.launch {
            try {
                val hasUnfinished = controller.activeRun.value?.isFinished == false
                if (!isStillDue(alarmId, expectedAt)) return@launch
                if (WatchdogPolicy.shouldStart(hasUnfinished, runPreferences.lastAlarmHandledAtMillis(), expectedAt)) {
                    Log.w(LOG_TAG, "Wächter startet Alarm $alarmId, der normale Alarm kam nicht")
                    if (!skipBecauseAway(alarmId) && controller.startRun(alarmId)) openRingingScreen(context)
                }
            } finally {
                pending.finish()
            }
        }
    }

    // Gelöschte, abgeschaltete oder per "früh wach" übersprungene Termine braucht der Wächter
    // nicht nachzuholen. Ist die Datenbank vor dem ersten Entsperren nicht lesbar, gilt der Termin.
    private suspend fun isStillDue(alarmId: Long, expectedAt: Long): Boolean = runCatching {
        val alarm = alarms.getAlarm(alarmId) ?: return false
        alarm.isEnabled && alarm.skippedOccurrenceMillis != expectedAt
    }.getOrDefault(true)

    // Weit weg von zu Hause: Termin gilt als erledigt, damit Wächter und Neustart nichts nachholen
    private suspend fun skipBecauseAway(alarmId: Long): Boolean {
        if (!locationGate.shouldSkip()) return false
        val now = time.now().toInstant()
        runPreferences.setLastAlarmHandledAtMillis(now.toEpochMilli())
        recorder.recordAway(alarmId, now)
        return true
    }

    private fun onFire(context: Context, intent: Intent) {
        val isTrial = intent.getBooleanExtra(EXTRA_TRIAL, false)
        val alarmId = if (isTrial) RingingController.TRIAL_ALARM_ID else intent.getLongExtra(EXTRA_ALARM_ID, -1L)

        val pending = goAsync()
        scope.launch {
            try {
                val skippedAway = !isTrial && skipBecauseAway(alarmId)
                val started = !skippedAway && controller.startRun(alarmId, isTrial)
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
        const val ACTION_WATCHDOG = "de.urbalarm.action.WATCHDOG"
        const val EXTRA_EXPECTED_AT = "expected_at"
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_TRIAL = "trial"
        private const val LOG_TAG = "urbalarm.alarm"
    }
}
