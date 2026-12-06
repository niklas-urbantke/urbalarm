package de.urbalarm.domain.run

import de.urbalarm.domain.model.Station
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
    // Stand von Orten, Master-Code und Ton beim Start. Scans werden nur hiergegen geprüft, damit
    // spätere Änderungen nichts bewirken und alles auch vor dem ersten Entsperren funktioniert.
    val snapshot: RunSnapshot = RunSnapshot(),
) {
    val currentTarget: String? get() = route.getOrNull(position)
    val scannedCount: Int get() = position
    val totalCount: Int get() = route.size
    val isFinished: Boolean get() = phase is RunPhase.Finished
}

data class RunSnapshot(
    val stations: List<Station> = emptyList(),
    val masterSecret: String? = null,
    val soundUri: String? = null,
) {
    fun stationName(id: String?): String? = stations.firstOrNull { it.id == id }?.name
}

sealed interface RunPhase {
    data object Ringing : RunPhase
    data class Cooldown(val endsAt: Instant) : RunPhase
    data class Finished(val at: Instant) : RunPhase
}
