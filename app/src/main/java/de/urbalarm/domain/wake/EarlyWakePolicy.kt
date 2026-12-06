package de.urbalarm.domain.wake

import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.schedule.NextOccurrence
import java.time.Duration
import java.time.ZonedDateTime

// Wer vor dem Wecker von selbst aufsteht, darf den anstehenden Termin in diesem Fenster abschalten.
object EarlyWakePolicy {

    val WINDOW: Duration = Duration.ofMinutes(60)

    fun canSkip(alarm: Alarm, now: ZonedDateTime): Boolean {
        val next = NextOccurrence.of(alarm, now) ?: return false
        return !now.isBefore(next.minus(WINDOW))
    }

    // Wiederholende Alarme verlieren nur diesen einen Termin, einmalige werden ausgeschaltet
    fun skipped(alarm: Alarm, now: ZonedDateTime): Alarm? {
        if (!canSkip(alarm, now)) return null
        val next = NextOccurrence.of(alarm, now) ?: return null
        return if (alarm.isRepeating) alarm.copy(skippedOccurrenceMillis = next.toInstant().toEpochMilli()) else alarm.copy(isEnabled = false)
    }
}
