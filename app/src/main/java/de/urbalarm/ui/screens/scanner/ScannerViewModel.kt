package de.urbalarm.ui.screens.scanner

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.scan.ScanResult
import de.urbalarm.domain.scan.ScanValidator
import de.urbalarm.domain.usecase.PrintedCodeImporter
import de.urbalarm.scanner.ProbeDecision
import de.urbalarm.scanner.ScannerListener
import de.urbalarm.scanner.liveness.CalibrationStore
import de.urbalarm.scanner.liveness.LivenessEvaluator
import de.urbalarm.scanner.liveness.LivenessMeasurement
import de.urbalarm.scanner.liveness.LivenessSample
import de.urbalarm.scanner.liveness.LivenessThresholds
import de.urbalarm.scanner.liveness.LivenessVerdict
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScannerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    stationRepository: StationRepository,
    masterCodeRepository: MasterCodeRepository,
    private val calibrationStore: CalibrationStore,
    private val importer: PrintedCodeImporter,
) : ViewModel(), ScannerListener {

    private data class ScanData(
        val stations: List<Station> = emptyList(),
        val masterCode: MasterCode? = null,
        val calibrations: Map<String, LivenessMeasurement> = emptyMap(),
    )

    private val mode = savedStateHandle.get<String>(ARG_MODE)?.let(ScannerMode::valueOf) ?: ScannerMode.Test

    // Eager, weil der Analyse-Thread synchron auf den aktuellen Stand zugreifen muss
    private val data: StateFlow<ScanData> = combine(
        stationRepository.observeStations(),
        masterCodeRepository.observeMasterCode(),
        calibrationStore.observeAll(),
    ) { stations, master, calibrations -> ScanData(stations, master, calibrations) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ScanData())

    private val phase = MutableStateFlow<ScanPhase>(ScanPhase.Searching)
    private val pendingImport = MutableStateFlow<PrintedCodeImporter.Candidate?>(null)
    private var feedbackJob: Job? = null

    val uiState: StateFlow<ScannerUiState> = combine(data, phase, pendingImport) { d, p, pending ->
        ScannerUiState(mode = mode, phase = p, calibrationRows = calibrationRows(d), pendingImport = pending)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ScannerUiState(mode = mode))

    override fun onCodeDetected(raw: String): ProbeDecision {
        if (mode == ScannerMode.Import) return onImportScanned(raw)
        val target = targetOf(raw)
        if (target != null) {
            feedbackJob?.cancel()
            phase.value = ScanPhase.Checking(target)
            return ProbeDecision.Probe
        }
        val d = data.value
        showFeedback(
            when (val result = ScanValidator.validate(raw, d.stations, d.masterCode)) {
                is ScanResult.Outdated -> ScanFeedback.Outdated(result.station.name)
                ScanResult.Foreign -> ScanFeedback.Foreign
                else -> ScanFeedback.Unknown
            },
        )
        return ProbeDecision.Ignore
    }

    override fun onProbeFinished(raw: String, sample: LivenessSample?) {
        val target = targetOf(raw) ?: return showFeedback(ScanFeedback.Unknown)
        if (sample == null) return showFeedback(ScanFeedback.NoTorch(target))

        val measurement = LivenessMeasurement.from(sample)
        // Rohwerte im Log helfen beim Einstellen der Grenzwerte auf einem neuen Gerät
        Log.i(LOG_TAG, "target=${target.key} mode=$mode $measurement contrast=${measurement.contrastRatio} drop=${measurement.contrastDrop}")
        when (mode) {
            ScannerMode.Test -> showFeedback(testFeedback(target, measurement))
            ScannerMode.Calibrate -> calibrate(target, measurement)
            ScannerMode.Import -> Unit
        }
    }

    // Import braucht keine Lampenmessung, es geht nur darum, welcher Ausdruck das ist
    private fun onImportScanned(raw: String): ProbeDecision {
        if (pendingImport.value != null) return ProbeDecision.Ignore
        viewModelScope.launch {
            when (val candidate = importer.classify(raw)) {
                is PrintedCodeImporter.Candidate.AlreadyActive -> showFeedback(ScanFeedback.AlreadyActive(candidate.name))
                PrintedCodeImporter.Candidate.NotUrbalarm -> showFeedback(ScanFeedback.Foreign)
                else -> pendingImport.value = candidate
            }
        }
        return ProbeDecision.Ignore
    }

    fun confirmDeletedStation(name: String) = finishImport { candidate ->
        val deleted = candidate as? PrintedCodeImporter.Candidate.DeletedStation ?: return@finishImport null
        importer.restoreDeleted(deleted, name) to name.trim()
    }

    fun confirmImport() = finishImport { candidate ->
        when (candidate) {
            is PrintedCodeImporter.Candidate.OutdatedStation -> importer.reactivateOutdated(candidate) to candidate.station.name
            is PrintedCodeImporter.Candidate.OtherMaster -> importer.adoptMaster(candidate) to null
            else -> null
        }
    }

    fun dismissImport() {
        pendingImport.value = null
    }

    private fun finishImport(action: suspend (PrintedCodeImporter.Candidate) -> Pair<PrintedCodeImporter.Result, String?>?) {
        val candidate = pendingImport.value ?: return
        viewModelScope.launch {
            val (result, name) = action(candidate) ?: return@launch
            pendingImport.value = null
            showFeedback(if (result == PrintedCodeImporter.Result.Imported) ScanFeedback.Imported(name) else ScanFeedback.ImportLocked)
        }
    }

    private fun testFeedback(target: ScanTarget, measurement: LivenessMeasurement): ScanFeedback {
        val thresholds = LivenessThresholds.resolve(data.value.calibrations, target.key)
        return when (LivenessEvaluator.evaluate(measurement, thresholds)) {
            is LivenessVerdict.Genuine -> ScanFeedback.Accepted(target, measurement)
            is LivenessVerdict.ScreenSuspected -> ScanFeedback.ScreenRejected(target, measurement)
            is LivenessVerdict.Inconclusive -> ScanFeedback.TooFar(target, measurement)
        }
    }

    private fun calibrate(target: ScanTarget, measurement: LivenessMeasurement) {
        if (!LivenessThresholds.isUsableReference(measurement)) {
            return showFeedback(ScanFeedback.CalibrationRejected(target, measurement))
        }
        viewModelScope.launch { calibrationStore.save(target.key, measurement) }
        showFeedback(ScanFeedback.Calibrated(target, measurement))
    }

    private fun targetOf(raw: String): ScanTarget? {
        val d = data.value
        return when (val result = ScanValidator.validate(raw, d.stations, d.masterCode)) {
            is ScanResult.StationMatch -> ScanTarget.Station(result.station.id, result.station.name)
            ScanResult.Master -> ScanTarget.Master
            else -> null
        }
    }

    private fun showFeedback(feedback: ScanFeedback) {
        feedbackJob?.cancel()
        phase.value = ScanPhase.Feedback(feedback)
        feedbackJob = viewModelScope.launch {
            delay(FEEDBACK_DURATION_MS)
            phase.value = ScanPhase.Searching
        }
    }

    private fun calibrationRows(d: ScanData): List<CalibrationRow> {
        val stationRows = d.stations.map { CalibrationRow(ScanTarget.Station(it.id, it.name), it.id in d.calibrations) }
        return stationRows + CalibrationRow(ScanTarget.Master, ScanTarget.Master.key in d.calibrations)
    }

    companion object {
        const val ARG_MODE = "mode"
        private const val FEEDBACK_DURATION_MS = 4_000L
        private const val STOP_TIMEOUT_MS = 5_000L
        private const val LOG_TAG = "urbalarm.scan"
    }
}
