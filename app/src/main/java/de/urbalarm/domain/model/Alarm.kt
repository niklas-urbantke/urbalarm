package de.urbalarm.domain.model

import java.time.DayOfWeek
import java.time.LocalTime

data class Alarm(
    val id: Long = NEW_ID,
    val time: LocalTime,
    // Leer bedeutet: einmalig, beim nächsten Erreichen der Uhrzeit
    val days: Set<DayOfWeek> = emptySet(),
    val isEnabled: Boolean = true,
    val lockWindowHours: Int = DEFAULT_LOCK_WINDOW_HOURS,
    // null bedeutet: Standard-Alarmton des Systems
    val soundUri: String? = null,
    val label: String = "",
    // Ein einzelner Termin, der wegen "früh wach" ausfällt (Zeitpunkt in Epoch-Millisekunden)
    val skippedOccurrenceMillis: Long? = null,
) {
    val isRepeating: Boolean get() = days.isNotEmpty()
    val isNew: Boolean get() = id == NEW_ID

    companion object {
        const val NEW_ID = 0L
        const val DEFAULT_LOCK_WINDOW_HOURS = 8
        const val MAX_LOCK_WINDOW_HOURS = 12
    }
}
