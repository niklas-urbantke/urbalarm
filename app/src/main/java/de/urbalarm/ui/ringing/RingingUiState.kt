package de.urbalarm.ui.ringing

import de.urbalarm.alarm.ScanAttemptResult

sealed interface RingingStage {
    data object Loading : RingingStage
    data class Ringing(val targetName: String) : RingingStage
    data class Cooldown(val targetName: String, val secondsLeft: Long) : RingingStage
    data class WakeCheckPending(val secondsLeft: Long) : RingingStage
    data class WakeCheck(val task: String, val secondsLeft: Long) : RingingStage
    data class Finished(val endedByMaster: Boolean) : RingingStage
}

data class RingingUiState(
    val stage: RingingStage = RingingStage.Loading,
    val scanned: Int = 0,
    val total: Int = 0,
    val penalties: Int = 0,
    val isTrial: Boolean = false,
    val isChecking: Boolean = false,
    val feedback: ScanAttemptResult? = null,
    // Eingabe für die Rechenaufgabe des Wach-Checks
    val answerInput: String = "",
    val answerWasWrong: Boolean = false,
)
