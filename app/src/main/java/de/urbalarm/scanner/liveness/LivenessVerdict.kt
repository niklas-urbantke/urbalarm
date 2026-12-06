package de.urbalarm.scanner.liveness

sealed interface LivenessVerdict {
    val measurement: LivenessMeasurement

    data class Genuine(override val measurement: LivenessMeasurement) : LivenessVerdict

    data class ScreenSuspected(override val measurement: LivenessMeasurement, val reason: Reason) : LivenessVerdict {
        enum class Reason { Reflection, PixelPattern }
    }

    // Zählt nie als bestanden, sonst könnte man die Prüfung einfach durch Wegdrehen umgehen
    data class Inconclusive(override val measurement: LivenessMeasurement) : LivenessVerdict
}
