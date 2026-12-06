package de.urbalarm.domain.run

import java.time.Duration

// Spielregeln eines Morgens. Die Standardwerte entsprechen dem abgestimmten Plan.
data class RunConfig(
    val cooldown: Duration = Duration.ofSeconds(60),
    val maxPenalties: Int = 3,
    val minStepsBetweenScans: Int = 5,
    // Wach-Check: so lange nach dem letzten Ort, dann so lange Zeit für die Rechenaufgabe
    val wakeCheckDelay: Duration = Duration.ofMinutes(5),
    val wakeCheckWindow: Duration = Duration.ofMinutes(2),
)
