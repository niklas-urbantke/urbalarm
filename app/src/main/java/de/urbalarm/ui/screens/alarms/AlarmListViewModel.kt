package de.urbalarm.ui.screens.alarms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.alarm.AlarmNotifications
import de.urbalarm.alarm.AlarmScheduler
import de.urbalarm.alarm.RingingController
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.guard.OverlayAnchor
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.schedule.NextOccurrence
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.domain.usecase.AlarmEditor
import de.urbalarm.domain.wake.EarlyWakePolicy
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import javax.inject.Inject

@HiltViewModel
class AlarmListViewModel @Inject constructor(
    alarmRepository: AlarmRepository,
    stationRepository: StationRepository,
    private val alarmEditor: AlarmEditor,
    private val ringingController: RingingController,
    private val alarmScheduler: AlarmScheduler,
    private val timeSource: TimeSource,
    private val notifications: AlarmNotifications,
    private val overlay: OverlayAnchor,
) : ViewModel() {

    private data class GuardPermissions(val fullScreen: Boolean = true, val overlay: Boolean = true)

    private val permissions = MutableStateFlow(GuardPermissions())

    val uiState: StateFlow<AlarmListUiState> = combine(
        alarmRepository.observeAlarms(),
        stationRepository.observeStations(),
        timeSource.ticks(),
        permissions,
    ) { alarms, stations, now, granted ->
        AlarmListUiState(
            items = alarms.map { alarm ->
                AlarmItem(
                    alarm = alarm,
                    untilNext = NextOccurrence.of(alarm, now)?.let { Duration.between(now, it) },
                    isLocked = LockWindowPolicy.isLocked(alarm, now),
                    canEarlyWake = EarlyWakePolicy.canSkip(alarm, now),
                )
            },
            hasEnoughStations = stations.size >= AlarmEditor.MIN_STATIONS,
            canShowFullScreen = granted.fullScreen,
            canRelaunch = granted.overlay,
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AlarmListUiState())

    private val eventChannel = Channel<AlarmListEvent>(Channel.BUFFERED)
    val events: Flow<AlarmListEvent> = eventChannel.receiveAsFlow()

    // Beim Zurückkehren aus den Einstellungen neu prüfen
    fun refreshPermissions() {
        permissions.value = GuardPermissions(fullScreen = notifications.canUseFullScreen(), overlay = overlay.isPermitted)
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch {
            when (alarmEditor.setEnabled(id, enabled)) {
                is AlarmEditor.Result.Rejected -> eventChannel.send(AlarmListEvent.ToggleBlockedByLock)
                AlarmEditor.Result.NotEnoughStations -> eventChannel.send(AlarmListEvent.NotEnoughStations)
                else -> Unit
            }
        }
    }

    // Probealarm: läuft wie ein echter Alarm, lässt sich aber jederzeit abbrechen
    fun startTrial() {
        viewModelScope.launch {
            val event = when {
                !uiState.value.hasEnoughStations -> AlarmListEvent.NotEnoughStations
                ringingController.startRun(RingingController.TRIAL_ALARM_ID, isTrial = true) -> AlarmListEvent.OpenRinging
                else -> AlarmListEvent.RunAlreadyActive
            }
            eventChannel.send(event)
        }
    }

    // Zeitversetzt über den AlarmManager, damit man das Handy vorher sperren kann
    fun scheduleTrial() {
        viewModelScope.launch {
            if (!uiState.value.hasEnoughStations) return@launch eventChannel.send(AlarmListEvent.NotEnoughStations)
            val triggerAt = timeSource.now().plusSeconds(TRIAL_DELAY_SECONDS).toInstant().toEpochMilli()
            alarmScheduler.scheduleTrial(triggerAt)
            eventChannel.send(AlarmListEvent.TrialScheduled)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        const val TRIAL_DELAY_SECONDS = 30L
    }
}
