package de.urbalarm.ui.screens.codes

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.StationRepository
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
    private val printSheetExporter: PrintSheetExporter,
) : ViewModel() {

    val uiState: StateFlow<CodesUiState> =
        combine(stationRepository.observeStations(), masterCodeRepository.observeMasterCode()) { stations, master ->
            CodesUiState(stations = stations, masterCode = master, isLoading = false)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CodesUiState())

    private val eventChannel = Channel<CodesEvent>(Channel.BUFFERED)
    val events: Flow<CodesEvent> = eventChannel.receiveAsFlow()

    fun addStation(name: String) = launchIfNamed(name) { stationRepository.addStation(it) }

    fun renameStation(id: String, name: String) = launchIfNamed(name) { stationRepository.renameStation(id, it) }

    fun regenerateStation(id: String) {
        viewModelScope.launch { stationRepository.regenerateSecret(id) }
    }

    fun deleteStation(id: String) {
        viewModelScope.launch { stationRepository.deleteStation(id) }
    }

    fun regenerateMaster() {
        viewModelScope.launch { masterCodeRepository.regenerate() }
    }

    fun exportPdf(uri: Uri) {
        viewModelScope.launch {
            val result = runCatching {
                val stations = stationRepository.getStations()
                val master = masterCodeRepository.getMasterCode()
                withContext(Dispatchers.IO) { printSheetExporter.exportTo(uri, stations, master) }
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
