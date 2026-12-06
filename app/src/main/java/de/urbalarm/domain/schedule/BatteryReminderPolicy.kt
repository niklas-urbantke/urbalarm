package de.urbalarm.domain.schedule

import de.urbalarm.domain.model.Alarm
import java.time.Duration
import java.time.ZonedDateTime

// Abendliche Erinnerung ans Laden: zu Beginn der Sperrfrist vor dem nächsten Alarm, mindestens
// aber einige Stunden vorher, damit noch Zeit zum Laden bleibt.
object BatteryReminderPolicy {

    const val LOW_BATTERY_PERCENT = 30
    private val MIN_LEAD: Duration = Duration.ofHours(8)

    fun reminderTime(alarms: List<Alarm>, now: ZonedDateTime): ZonedDateTime? {
        val (alarm, next) = NextOccurrence.earliest(alarms, now) ?: return null
        val lead = maxOf(Duration.ofHours(alarm.lockWindowHours.toLong()), MIN_LEAD)
        val at = next.minus(lead)
        return at.takeIf { it.isAfter(now) }
    }

    fun shouldWarn(levelPercent: Int, isCharging: Boolean): Boolean = !isCharging && levelPercent < LOW_BATTERY_PERCENT
}
