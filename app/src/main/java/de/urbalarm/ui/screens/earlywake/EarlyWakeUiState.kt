package de.urbalarm.ui.screens.earlywake

import de.urbalarm.domain.wake.AwakeProof
import de.urbalarm.domain.wake.MathTask

enum class EarlyWakeStep { Math, Characters, Phrase, Done, NotAllowed }

data class EarlyWakeUiState(
    val step: EarlyWakeStep = EarlyWakeStep.Math,
    val task: MathTask? = null,
    val proof: AwakeProof? = null,
    val answerInput: String = "",
    val textInput: String = "",
    val showError: Boolean = false,
)
