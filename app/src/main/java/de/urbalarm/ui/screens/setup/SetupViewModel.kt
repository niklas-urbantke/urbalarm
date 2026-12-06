package de.urbalarm.ui.screens.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.alarm.TrialStarter
import de.urbalarm.domain.repository.SetupPreferences
import de.urbalarm.setup.SetupAction
import de.urbalarm.setup.SetupCheck
import de.urbalarm.setup.SetupItem
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val setupCheck: SetupCheck,
    private val setupPreferences: SetupPreferences,
    private val trialStarter: TrialStarter,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SetupUiState())
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    private val eventChannel = Channel<SetupEvent>(Channel.BUFFERED)
    val events: Flow<SetupEvent> = eventChannel.receiveAsFlow()

    fun refresh() {
        viewModelScope.launch { _uiState.value = SetupUiState(setupCheck.status()) }
    }

    fun action(item: SetupItem): SetupAction = setupCheck.action(item)

    fun startTrial() = launchTrial(trialStarter::startNow)

    fun scheduleTrial() = launchTrial(trialStarter::scheduleDelayed)

    fun finish() {
        viewModelScope.launch {
            setupPreferences.setCompleted()
            eventChannel.send(SetupEvent.Finished)
        }
    }

    private fun launchTrial(start: suspend () -> TrialStarter.Result) {
        viewModelScope.launch {
            val event = when (start()) {
                TrialStarter.Result.Started -> SetupEvent.OpenRinging
                TrialStarter.Result.Scheduled -> SetupEvent.TrialScheduled
                TrialStarter.Result.NotEnoughStations -> SetupEvent.NotEnoughStations
                TrialStarter.Result.AlreadyRunning -> SetupEvent.RunAlreadyActive
            }
            eventChannel.send(event)
        }
    }
}
