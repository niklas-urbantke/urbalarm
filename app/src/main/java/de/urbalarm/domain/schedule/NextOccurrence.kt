package de.urbalarm.domain.schedule

import de.urbalarm.domain.model.Alarm
import java.time.ZonedDateTime

object NextOccurrence {

    private const val DAYS_TO_SEARCH = 8L

    // Nächster Klingelzeitpunkt strikt nach "now". Fällt die Uhrzeit in die Lücke der
    // Sommerzeitumstellung, verschiebt ZonedDateTime sie automatisch nach hinten.
    fun of(alarm: Alarm, now: ZonedDateTime): ZonedDateTime? {
        if (!alarm.isEnabled) return null
        for (offset in 0 until DAYS_TO_SEARCH) {
            val date = now.toLocalDate().plusDays(offset)
            if (alarm.isRepeating && date.dayOfWeek !in alarm.days) continue
            val candidate = ZonedDateTime.of(date, alarm.time, now.zone)
            if (candidate.isAfter(now)) return candidate
        }
        return null
    }

    // Der früheste Alarm von allen, z. B. für das Widget oder die Statusleiste.
    fun earliest(alarms: List<Alarm>, now: ZonedDateTime): Pair<Alarm, ZonedDateTime>? =
        alarms.mapNotNull { alarm -> of(alarm, now)?.let { alarm to it } }.minByOrNull { it.second }
}
