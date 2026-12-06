package de.urbalarm.alarm

// Rückmeldung an den Klingel-Bildschirm nach einem Scanversuch.
sealed interface ScanAttemptResult {
    data class Accepted(val stationName: String) : ScanAttemptResult
    data object Completed : ScanAttemptResult
    data object EndedByMaster : ScanAttemptResult
    data class WrongStation(val expectedName: String) : ScanAttemptResult
    data class NotEnoughSteps(val required: Int, val counted: Long) : ScanAttemptResult
    data object ScreenSuspected : ScanAttemptResult
    data object TooFar : ScanAttemptResult
    data class Outdated(val stationName: String) : ScanAttemptResult
    data object Unknown : ScanAttemptResult
    data object NoActiveRun : ScanAttemptResult
}
