package de.urbalarm.alarm

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.MainActivity
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.schedule.NextOccurrence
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
            if (next == null) cancel(alarm.id) else schedule(alarm.id, next.toInstant().toEpochMilli())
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

    // Für den Neustart vor dem ersten Entsperren: Termine direkt aus dem Spiegel eintragen
    fun scheduleAt(alarmId: Long, triggerAtMillis: Long) = schedule(alarmId, triggerAtMillis)

    fun cancel(alarmId: Long) {
        alarmManager.cancel(firePendingIntent(alarmId))
    }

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
    }
}
