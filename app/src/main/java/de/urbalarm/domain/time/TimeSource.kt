package de.urbalarm.domain.time

import kotlinx.coroutines.flow.Flow
import java.time.ZonedDateTime

// Aktuelle Zeit als austauschbare Quelle, damit Regeln testbar bleiben.
interface TimeSource {
    fun now(): ZonedDateTime

    // Liefert die aktuelle Zeit sofort und danach regelmäßig neu, z. B. für Countdowns
    fun ticks(): Flow<ZonedDateTime>
}
