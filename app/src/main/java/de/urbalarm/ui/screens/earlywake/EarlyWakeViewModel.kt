package de.urbalarm.ui.screens.earlywake

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.domain.usecase.EarlyWakeSkip
import de.urbalarm.domain.wake.AwakeProof
import de.urbalarm.domain.wake.MathTask
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

// Drei Schritte, bevor der heutige Alarm ausfällt: Rechenaufgabe, 40 Zeichen, "I AM AWAKE".
@HiltViewModel
class EarlyWakeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val earlyWakeSkip: EarlyWakeSkip,
) : ViewModel() {

    private val alarmId: Long = checkNotNull(savedStateHandle[ARG_ALARM_ID])

    private val _uiState = MutableStateFlow(EarlyWakeUiState(task = MathTask.generate(Random.Default), proof = AwakeProof.generate(Random.Default)))
    val uiState: StateFlow<EarlyWakeUiState> = _uiState.asStateFlow()

    fun appendDigit(digit: Int) = _uiState.update {
        if (it.answerInput.length < MAX_ANSWER_DIGITS) it.copy(answerInput = it.answerInput + digit, showError = false) else it
    }

    fun deleteDigit() = _uiState.update { it.copy(answerInput = it.answerInput.dropLast(1), showError = false) }

    fun setText(text: String) = _uiState.update { it.copy(textInput = text, showError = false) }

    fun submit() {
        val state = _uiState.value
        when (state.step) {
            EarlyWakeStep.Math ->
                if (state.task?.isCorrect(state.answerInput.toIntOrNull()) == true) next(EarlyWakeStep.Characters) else fail()
            EarlyWakeStep.Characters ->
                if (state.proof?.matches(state.textInput) == true) next(EarlyWakeStep.Phrase) else fail()
            EarlyWakeStep.Phrase ->
                if (AwakeProof.phraseMatches(state.textInput)) skipAlarm() else fail()
            EarlyWakeStep.Done, EarlyWakeStep.NotAllowed -> Unit
        }
    }

    private fun next(step: EarlyWakeStep) = _uiState.update { it.copy(step = step, textInput = "", showError = false) }

    // Falsche Rechenaufgabe: neue Aufgabe, damit man nicht durchprobiert
    private fun fail() = _uiState.update {
        val freshTask = if (it.step == EarlyWakeStep.Math) MathTask.generate(Random.Default) else it.task
        it.copy(showError = true, answerInput = "", task = freshTask)
    }

    private fun skipAlarm() {
        viewModelScope.launch {
            val skipped = earlyWakeSkip.skip(alarmId)
            _uiState.update { it.copy(step = if (skipped) EarlyWakeStep.Done else EarlyWakeStep.NotAllowed) }
        }
    }

    companion object {
        const val ARG_ALARM_ID = "alarmId"
        private const val MAX_ANSWER_DIGITS = 4
    }
}
