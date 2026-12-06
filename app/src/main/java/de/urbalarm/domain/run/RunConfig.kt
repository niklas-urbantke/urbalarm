package de.urbalarm.domain.run

import java.time.Duration

// Spielregeln eines Morgens. Die Standardwerte entsprechen dem abgestimmten Plan.
data class RunConfig(
    val cooldown: Duration = Duration.ofSeconds(60),
    val maxPenalties: Int = 3,
    val minStepsBetweenScans: Int = 5,
)
