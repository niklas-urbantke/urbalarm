package de.urbalarm.domain.stats

import java.time.Duration
import java.time.Instant

// Ein Morgen in der Statistik.
data class MorningRecord(
    val id: Long = 0,
    val alarmId: Long,
    val startedAt: Instant,
    val finishedAt: Instant,
    val outcome: Outcome,
    val penalties: Int = 0,
    // Wie oft der Morgen wegen eines verpassten Wach-Checks von vorn begann
    val restarts: Int = 0,
) {
    val duration: Duration get() = Duration.between(startedAt, finishedAt)

    enum class Outcome {
        // Alle Orte gescannt und Wach-Check bestanden
        Completed,
        // Master-Code oder ADB
        EmergencyExit,
        // Vor dem Wecker aufgestanden und abgeschaltet
        EarlyWake,
        // Nicht zu Hause, Alarm fiel aus
        Away,
    }
}
