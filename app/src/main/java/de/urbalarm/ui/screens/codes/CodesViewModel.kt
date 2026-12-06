package de.urbalarm.ui.screens.codes

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.model.MasterCodeRules
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.domain.usecase.StationEditor
import de.urbalarm.qr.PrintSheetExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class CodesViewModel @Inject constructor(
    private val stationRepository: StationRepository,
    private val masterCodeRepository: MasterCodeRepository,
    private val stationEditor: StationEditor,
    private val printSheetExporter: PrintSheetExporter,
    alarmRepository: AlarmRepository,
    timeSource: TimeSource,
) : ViewModel() {

    private val isLocked = combine(alarmRepository.observeAlarms(), timeSource.ticks()) { alarms, now ->
        !LockWindowPolicy.canChangeStations(alarms, now)
    }

    val uiState: StateFlow<CodesUiState> =
        combine(stationRepository.observeStations(), masterCodeRepository.observeMasterCode(), isLocked) { stations, master, locked ->
            CodesUiState(stations = stations, masterCode = master, isLoading = false, isLocked = locked)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CodesUiState())

    private val eventChannel = Channel<CodesEvent>(Channel.BUFFERED)
    val events: Flow<CodesEvent> = eventChannel.receiveAsFlow()

    fun addStation(name: String) = launchIfNamed(name) { stationRepository.addStation(it) }

    fun renameStation(id: String, name: String) = launchIfNamed(name) { stationRepository.renameStation(id, it) }

    fun setNeverFirst(id: String, neverFirst: Boolean) {
        viewModelScope.launch { stationRepository.setNeverFirst(id, neverFirst) }
    }

    fun regenerateStation(id: String) {
        viewModelScope.launch { report(stationEditor.regenerate(id)) }
    }

    fun deleteStation(id: String) {
        viewModelScope.launch { report(stationEditor.delete(id)) }
    }

    private suspend fun report(result: StationEditor.Result) {
        when (result) {
            StationEditor.Result.Done -> Unit
            StationEditor.Result.Locked -> eventChannel.send(CodesEvent.BlockedByLock)
            StationEditor.Result.WouldLeaveTooFew -> eventChannel.send(CodesEvent.BlockedTooFew)
        }
    }

    fun regenerateMaster() {
        viewModelScope.launch { masterCodeRepository.regenerate() }
    }

    fun setMasterText(text: String) {
        if (!MasterCodeRules.isValid(text)) return
        viewModelScope.launch {
            masterCodeRepository.setSecret(MasterCodeRules.normalize(text))
            eventChannel.send(CodesEvent.MasterTextSaved)
        }
    }

    fun exportPdf(uri: Uri, target: PrintTarget) {
        viewModelScope.launch {
            val result = runCatching {
                val selection = when (target) {
                    PrintTarget.All -> PrintSheetExporter.Selection.All(stationRepository.getStations(), masterCodeRepository.getMasterCode())
                    is PrintTarget.Station -> PrintSheetExporter.Selection.SingleStation(target.station)
                    PrintTarget.Master -> PrintSheetExporter.Selection.SingleMaster(masterCodeRepository.getMasterCode())
                }
                withContext(Dispatchers.IO) { printSheetExporter.exportTo(uri, selection) }
            }
            eventChannel.send(if (result.isSuccess) CodesEvent.ExportSucceeded else CodesEvent.ExportFailed)
        }
    }

    private fun launchIfNamed(name: String, action: suspend (String) -> Unit) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { action(trimmed) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
