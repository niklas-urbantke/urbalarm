package de.urbalarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.di.ApplicationScope
import de.urbalarm.domain.repository.RunPreferences
import de.urbalarm.domain.repository.ScheduleMirror
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.domain.usecase.MorningRecorder
import de.urbalarm.location.LocationGate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.Duration
import javax.inject.Inject

// Nach einem Neustart: laufenden Weckvorgang fortsetzen, Alarme wieder eintragen und einen
// verpassten Alarm sofort nachholen. Läuft schon vor dem ersten Entsperren (Direct Boot).
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var controller: RingingController
    @Inject lateinit var scheduleSync: AlarmScheduleSync
    @Inject lateinit var scheduler: AlarmScheduler
    @Inject lateinit var mirror: ScheduleMirror
    @Inject lateinit var runPreferences: RunPreferences
    @Inject lateinit var unlockState: DeviceUnlockState
    @Inject lateinit var time: TimeSource
    @Inject lateinit var locationGate: LocationGate
    @Inject lateinit var recorder: MorningRecorder
    @Inject @ApplicationScope lateinit var scope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED_ACTIONS) return
        val pending = goAsync()
        scope.launch {
            try {
                controller.resumeIfActive(startService = true)
                catchUpMissedAlarm()
                if (unlockState.isUnlocked) {
                    scheduleSync.start()
                    scheduleSync.resyncNow()
                } else {
                    rescheduleFromMirror()
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun rescheduleFromMirror() {
        val now = time.now().toInstant().toEpochMilli()
        mirror.read()?.triggers?.filter { it.triggerAtMillis > now }?.forEach { scheduler.scheduleAt(it.alarmId, it.triggerAtMillis) }
    }

    // War das Handy zur Weckzeit aus, klingelt es direkt nach dem Hochfahren. Sonst könnte man
    // den Alarm einfach durch Ausschalten über Nacht umgehen.
    private suspend fun catchUpMissedAlarm() {
        val now = time.now().toInstant().toEpochMilli()
        val missed = mirror.read()?.triggers
            ?.filter { it.triggerAtMillis <= now && now - it.triggerAtMillis <= MISSED_GRACE.toMillis() }
            ?.filter { it.triggerAtMillis > runPreferences.lastAlarmHandledAtMillis() }
            ?.maxByOrNull { it.triggerAtMillis }
            ?: return
        if (locationGate.shouldSkip()) {
            runPreferences.setLastAlarmHandledAtMillis(now)
            recorder.recordAway(missed.alarmId, time.now().toInstant())
            return
        }
        Log.i(LOG_TAG, "Verpassten Alarm ${missed.alarmId} nach dem Neustart nachgeholt")
        controller.startRun(missed.alarmId)
    }

    private companion object {
        val HANDLED_ACTIONS = setOf(
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
        val MISSED_GRACE: Duration = Duration.ofHours(6)
        const val LOG_TAG = "urbalarm.boot"
    }
}
