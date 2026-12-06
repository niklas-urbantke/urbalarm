package de.urbalarm.ui.ringing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.alarm.RingingController
import de.urbalarm.alarm.ScanAttemptResult
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.StationRepository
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
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class RingingViewModel @Inject constructor(
    private val controller: RingingController,
    stationRepository: StationRepository,
    masterCodeRepository: MasterCodeRepository,
    private val timeSource: TimeSource,
) : ViewModel(), ScannerListener {

    private data class ScanFeedbackState(val isChecking: Boolean = false, val feedback: ScanAttemptResult? = null)

    // Eager, weil der Analyse-Thread synchron darauf zugreift
    private val stations: StateFlow<List<Station>> =
        stationRepository.observeStations().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val masterCode: StateFlow<MasterCode?> =
        masterCodeRepository.observeMasterCode().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val scanState = MutableStateFlow(ScanFeedbackState())
    private var feedbackJob: Job? = null

    val uiState: StateFlow<RingingUiState> =
        combine(controller.activeRun, stations, scanState, secondTicks()) { run, stationList, scan, now ->
            toUiState(run, stationList, scan, now)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), RingingUiState())

    override fun onCodeDetected(raw: String): ProbeDecision {
        val result = ScanValidator.validate(raw, stations.value, masterCode.value)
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

    private fun toUiState(run: ActiveRun?, stationList: List<Station>, scan: ScanFeedbackState, now: Instant): RingingUiState {
        run ?: return RingingUiState(stage = RingingStage.Finished(endedByMaster = false))
        val targetName = stationList.firstOrNull { it.id == run.currentTarget }?.name.orEmpty()
        val stage = when (val phase = run.phase) {
            RunPhase.Ringing -> RingingStage.Ringing(targetName)
            is RunPhase.Cooldown -> RingingStage.Cooldown(targetName, Duration.between(now, phase.endsAt).seconds.coerceAtLeast(0))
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
    }
}
