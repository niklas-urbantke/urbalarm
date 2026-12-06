package de.urbalarm.ui.ringing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.alarm.RingingController
import de.urbalarm.alarm.ScanAttemptResult
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.run.ActiveRun
import de.urbalarm.domain.run.RunPhase
import de.urbalarm.domain.scan.ScanResult
import de.urbalarm.domain.scan.ScanValidator
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.scanner.ProbeDecision
import de.urbalarm.scanner.ScannerListener
import de.urbalarm.scanner.liveness.LivenessSample
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

// Arbeitet nur mit der Momentaufnahme im laufenden Vorgang, nie mit der Datenbank. So funktioniert
// der Bildschirm auch nach einem Neustart, bevor das Handy entsperrt wurde.
@HiltViewModel
class RingingViewModel @Inject constructor(
    private val controller: RingingController,
    private val timeSource: TimeSource,
) : ViewModel(), ScannerListener {

    private data class ScanFeedbackState(val isChecking: Boolean = false, val feedback: ScanAttemptResult? = null)
    private data class AnswerState(val input: String = "", val wasWrong: Boolean = false)

    private val scanState = MutableStateFlow(ScanFeedbackState())
    private val answerState = MutableStateFlow(AnswerState())
    private var feedbackJob: Job? = null

    val uiState: StateFlow<RingingUiState> =
        combine(controller.activeRun, scanState, answerState, secondTicks()) { run, scan, answer, now ->
            toUiState(run, scan, now).copy(answerInput = answer.input, answerWasWrong = answer.wasWrong)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), RingingUiState())

    override fun onCodeDetected(raw: String): ProbeDecision {
        val snapshot = controller.activeRun.value?.snapshot ?: return ProbeDecision.Ignore
        val result = ScanValidator.validate(raw, snapshot.stations, snapshot.masterSecret?.let(::MasterCode))
        if (result is ScanResult.StationMatch || result is ScanResult.Master) {
            feedbackJob?.cancel()
            scanState.value = ScanFeedbackState(isChecking = true)
            return ProbeDecision.Probe
        }
        // Fremde, unbekannte oder alte Codes brauchen keine Messung mit der Lampe
        viewModelScope.launch { showFeedback(controller.handleScan(raw, null)) }
        return ProbeDecision.Ignore
    }

    override fun onProbeFinished(raw: String, sample: LivenessSample?) {
        viewModelScope.launch { showFeedback(controller.handleScan(raw, sample)) }
    }

    fun appendDigit(digit: Int) {
        answerState.update { if (it.input.length < MAX_ANSWER_DIGITS) AnswerState(it.input + digit) else it }
    }

    fun deleteDigit() {
        answerState.update { AnswerState(it.input.dropLast(1)) }
    }

    fun submitAnswer() {
        val input = answerState.value.input
        viewModelScope.launch {
            val passed = controller.answerWakeCheck(input.toIntOrNull())
            answerState.value = AnswerState(wasWrong = !passed)
        }
    }

    fun cancelTrial() {
        viewModelScope.launch { controller.cancelTrial() }
    }

    private fun showFeedback(result: ScanAttemptResult) {
        feedbackJob?.cancel()
        scanState.value = ScanFeedbackState(feedback = result)
        feedbackJob = viewModelScope.launch {
            delay(FEEDBACK_DURATION_MS)
            scanState.value = ScanFeedbackState()
        }
    }

    private fun toUiState(run: ActiveRun?, scan: ScanFeedbackState, now: Instant): RingingUiState {
        run ?: return RingingUiState(stage = RingingStage.Finished(endedByMaster = false))
        val targetName = run.snapshot.stationName(run.currentTarget).orEmpty()
        val stage = when (val phase = run.phase) {
            RunPhase.Ringing -> RingingStage.Ringing(targetName)
            is RunPhase.Cooldown -> RingingStage.Cooldown(targetName, secondsUntil(now, phase.endsAt))
            is RunPhase.WakeCheckPending -> RingingStage.WakeCheckPending(secondsUntil(now, phase.at))
            is RunPhase.WakeCheck -> RingingStage.WakeCheck(
                task = "${phase.task.left} ${phase.task.operator.symbol} ${phase.task.right}",
                secondsLeft = secondsUntil(now, phase.deadline),
            )
            is RunPhase.Finished -> RingingStage.Finished(run.endedByMaster)
        }
        return RingingUiState(
            stage = stage,
            scanned = run.scannedCount,
            total = run.totalCount,
            penalties = run.penaltiesAdded,
            isTrial = run.isTrial,
            isChecking = scan.isChecking,
            feedback = scan.feedback,
        )
    }

    private fun secondsUntil(now: Instant, at: Instant) = Duration.between(now, at).seconds.coerceAtLeast(0)

    private fun secondTicks(): Flow<Instant> = flow {
        while (true) {
            emit(timeSource.now().toInstant())
            delay(TICK_MS)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        const val FEEDBACK_DURATION_MS = 4_000L
        const val TICK_MS = 250L
        const val MAX_ANSWER_DIGITS = 4
    }
}
