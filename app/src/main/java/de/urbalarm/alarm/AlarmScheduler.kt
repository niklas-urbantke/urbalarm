package de.urbalarm.alarm

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.MainActivity
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.schedule.NextOccurrence
import de.urbalarm.domain.schedule.WatchdogPolicy
import de.urbalarm.domain.time.TimeSource
import javax.inject.Inject
import javax.inject.Singleton

// Trägt die Alarme beim System ein. setAlarmClock ist exakt, übersteht Doze und zeigt den
// Wecker in der Statusleiste an.
@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val time: TimeSource,
) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun sync(alarms: List<Alarm>) {
        val now = time.now()
        alarms.forEach { alarm ->
            val next = NextOccurrence.of(alarm, now)
            if (next == null) {
                cancel(alarm.id)
            } else {
                val triggerAt = next.toInstant().toEpochMilli()
                schedule(alarm.id, triggerAt)
                // In der Sperrfrist bleibt ein bestehender Wächter unangetastet, sonst könnte eine
                // zurückgestellte Uhr ihn nachträglich verschieben
                if (!LockWindowPolicy.isLocked(alarm, now) || !hasWatchdog(alarm.id)) scheduleWatchdog(alarm.id, triggerAt)
            }
        }
    }

    // Probealarm über denselben Weg wie ein echter Alarm, z. B. um den Sperrbildschirm zu testen
    @SuppressLint("MissingPermission")
    fun scheduleTrial(triggerAtMillis: Long) {
        val intent = Intent(context, AlarmReceiver::class.java)
            .setAction(AlarmReceiver.ACTION_FIRE)
            .putExtra(AlarmReceiver.EXTRA_TRIAL, true)
        val operation = PendingIntent.getBroadcast(context, TRIAL_REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent()), operation)
    }

    // Ungenau reicht hier, ein paar Minuten Verschiebung spielen für die Akku-Erinnerung keine Rolle
    fun scheduleBatteryReminder(triggerAtMillis: Long?) {
        val operation = PendingIntent.getBroadcast(
            context,
            BATTERY_REQUEST_CODE,
            Intent(context, BatteryReminderReceiver::class.java).setAction(BatteryReminderReceiver.ACTION_CHECK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (triggerAtMillis == null) alarmManager.cancel(operation) else alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
    }

    // Für den Neustart vor dem ersten Entsperren: Termine direkt aus dem Spiegel eintragen
    fun scheduleAt(alarmId: Long, triggerAtMillis: Long) = schedule(alarmId, triggerAtMillis)

    fun cancel(alarmId: Long) {
        alarmManager.cancel(firePendingIntent(alarmId))
        alarmManager.cancel(watchdogPendingIntent(alarmId, 0))
    }

    @SuppressLint("MissingPermission")
    private fun scheduleWatchdog(alarmId: Long, triggerAtWallMillis: Long) {
        val elapsedAt = WatchdogPolicy.elapsedTrigger(triggerAtWallMillis, System.currentTimeMillis(), SystemClock.elapsedRealtime())
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, elapsedAt, watchdogPendingIntent(alarmId, triggerAtWallMillis))
    }

    private fun hasWatchdog(alarmId: Long): Boolean {
        val intent = watchdogIntent(alarmId, 0)
        return PendingIntent.getBroadcast(context, watchdogRequestCode(alarmId), intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE) != null
    }

    private fun watchdogPendingIntent(alarmId: Long, expectedAtWallMillis: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        watchdogRequestCode(alarmId),
        watchdogIntent(alarmId, expectedAtWallMillis),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun watchdogIntent(alarmId: Long, expectedAtWallMillis: Long) = Intent(context, AlarmReceiver::class.java)
        .setAction(AlarmReceiver.ACTION_WATCHDOG)
        .putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
        .putExtra(AlarmReceiver.EXTRA_EXPECTED_AT, expectedAtWallMillis)

    // Eigener Bereich für Request-Codes, damit sich Wächter und eigentlicher Alarm nicht überschreiben
    private fun watchdogRequestCode(alarmId: Long) = WATCHDOG_REQUEST_OFFSET + alarmId.toInt()

    // Lint kennt nur SCHEDULE_EXACT_ALARM. Wecker-Apps bekommen ab Android 13 stattdessen
    // USE_EXACT_ALARM, das ohne Rückfrage gilt und im Manifest steht.
    @SuppressLint("MissingPermission")
    private fun schedule(alarmId: Long, triggerAtMillis: Long) {
        val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent())
        alarmManager.setAlarmClock(info, firePendingIntent(alarmId))
    }

    private fun firePendingIntent(alarmId: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)
            .setAction(AlarmReceiver.ACTION_FIRE)
            .putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
        return PendingIntent.getBroadcast(context, alarmId.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    // Tipp auf das Wecker-Symbol in der Statusleiste öffnet die App
    private fun showPendingIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        SHOW_REQUEST_CODE,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private companion object {
        const val SHOW_REQUEST_CODE = -1
        const val TRIAL_REQUEST_CODE = -2
        const val BATTERY_REQUEST_CODE = -3
        const val WATCHDOG_REQUEST_OFFSET = 1_000_000
    }
}
