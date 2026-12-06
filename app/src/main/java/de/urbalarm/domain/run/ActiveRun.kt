package de.urbalarm.domain.run

import java.time.Instant

// Ein laufender Weckvorgang. route enthält die Orts-ids in Scan-Reihenfolge, inklusive
// eingeschobener Strafcodes, position zeigt auf den nächsten zu scannenden Ort.
data class ActiveRun(
    val alarmId: Long,
    val startedAt: Instant,
    val route: List<String>,
    val position: Int = 0,
    val phase: RunPhase = RunPhase.Ringing,
    val penaltiesAdded: Int = 0,
    // Stand des Schrittzählers beim letzten gültigen Scan, null ohne Schrittzähler
    val stepsAtLastScan: Long? = null,
    val endedByMaster: Boolean = false,
    // Probealarm: lässt sich jederzeit abbrechen und zählt nicht in der Statistik
    val isTrial: Boolean = false,
    // Orte, die nie als Strafcode eingeschoben werden (siehe Station.neverFirst)
    val neverFirst: Set<String> = emptySet(),
) {
    val currentTarget: String? get() = route.getOrNull(position)
    val scannedCount: Int get() = position
    val totalCount: Int get() = route.size
    val isFinished: Boolean get() = phase is RunPhase.Finished
}

sealed interface RunPhase {
    data object Ringing : RunPhase
    data class Cooldown(val endsAt: Instant) : RunPhase
    data class Finished(val at: Instant) : RunPhase
}
