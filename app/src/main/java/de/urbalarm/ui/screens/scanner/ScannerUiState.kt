package de.urbalarm.ui.screens.scanner

import de.urbalarm.domain.usecase.PrintedCodeImporter
import de.urbalarm.scanner.liveness.LivenessMeasurement

// Was gescannt wurde, unabhängig davon, wie es angezeigt wird.
sealed interface ScanTarget {
    val key: String

    data class Station(override val key: String, val name: String) : ScanTarget
    data object Master : ScanTarget {
        override val key: String = de.urbalarm.scanner.liveness.CalibrationStore.MASTER_KEY
    }
}

sealed interface ScanFeedback {
    data class Accepted(val target: ScanTarget, val measurement: LivenessMeasurement) : ScanFeedback
    data class ScreenRejected(val target: ScanTarget, val measurement: LivenessMeasurement) : ScanFeedback
    data class TooFar(val target: ScanTarget, val measurement: LivenessMeasurement) : ScanFeedback
    data class Calibrated(val target: ScanTarget, val measurement: LivenessMeasurement) : ScanFeedback
    data class CalibrationRejected(val target: ScanTarget, val measurement: LivenessMeasurement) : ScanFeedback
    data class NoTorch(val target: ScanTarget) : ScanFeedback
    data class Outdated(val stationName: String) : ScanFeedback
    data object Unknown : ScanFeedback
    data object Foreign : ScanFeedback
    data class Imported(val name: String?) : ScanFeedback
    data object ImportLocked : ScanFeedback
    data class AlreadyActive(val name: String?) : ScanFeedback
}

sealed interface ScanPhase {
    data object Searching : ScanPhase
    data class Checking(val target: ScanTarget) : ScanPhase
    data class Feedback(val feedback: ScanFeedback) : ScanPhase
}

data class CalibrationRow(val target: ScanTarget, val isCalibrated: Boolean)

data class ScannerUiState(
    val mode: ScannerMode = ScannerMode.Test,
    val phase: ScanPhase = ScanPhase.Searching,
    val calibrationRows: List<CalibrationRow> = emptyList(),
    // Eingescannter Ausdruck, für den gerade eine Rückfrage offen ist
    val pendingImport: PrintedCodeImporter.Candidate? = null,
)
