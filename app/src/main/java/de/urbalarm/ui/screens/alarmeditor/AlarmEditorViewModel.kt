package de.urbalarm.ui.screens.alarmeditor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.alarm.AlarmSounds
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.domain.usecase.AlarmEditor
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class AlarmEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val alarmRepository: AlarmRepository,
    private val alarmEditor: AlarmEditor,
    private val alarmSounds: AlarmSounds,
    private val timeSource: TimeSource,
) : ViewModel() {

    private val alarmId: Long = savedStateHandle.get<Long>(ARG_ALARM_ID) ?: Alarm.NEW_ID

    private val _uiState = MutableStateFlow(AlarmEditorUiState())
    val uiState: StateFlow<AlarmEditorUiState> = _uiState.asStateFlow()

    private val eventChannel = Channel<AlarmEditorEvent>(Channel.BUFFERED)
    val events: Flow<AlarmEditorEvent> = eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            val stored = if (alarmId == Alarm.NEW_ID) null else alarmRepository.getAlarm(alarmId)
            val draft = stored ?: Alarm(time = AlarmEditorUiState.DEFAULT_TIME)
            _uiState.value = AlarmEditorUiState(
                draft = draft,
                isLoading = false,
                isLocked = stored != null && LockWindowPolicy.isLocked(stored, timeSource.now()),
                soundTitle = alarmSounds.title(draft.soundUri),
            )
        }
    }

    fun setTime(time: LocalTime) = updateDraft { it.copy(time = time) }

    fun toggleDay(day: DayOfWeek) = updateDraft { alarm ->
        alarm.copy(days = if (day in alarm.days) alarm.days - day else alarm.days + day)
    }

    fun setLockWindow(hours: Int) = updateDraft { it.copy(lockWindowHours = hours.coerceIn(0, Alarm.MAX_LOCK_WINDOW_HOURS)) }

    fun setSound(uri: String?) {
        updateDraft { it.copy(soundUri = uri) }
        _uiState.update { it.copy(soundTitle = alarmSounds.title(uri)) }
    }

    fun save() {
        viewModelScope.launch {
            // Ein neuer oder gespeicherter Alarm wird beim Speichern immer aktiv
            val event = when (val result = alarmEditor.save(_uiState.value.draft.copy(isEnabled = true))) {
                is AlarmEditor.Result.Saved -> AlarmEditorEvent.Saved
                is AlarmEditor.Result.Rejected -> AlarmEditorEvent.Rejected(result.reason)
                AlarmEditor.Result.NotEnoughStations -> AlarmEditorEvent.NotEnoughStations
                else -> null
            }
            event?.let { eventChannel.send(it) }
        }
    }

    fun delete() {
        viewModelScope.launch {
            when (val result = alarmEditor.delete(alarmId)) {
                AlarmEditor.Result.Deleted -> eventChannel.send(AlarmEditorEvent.Deleted)
                is AlarmEditor.Result.Rejected -> eventChannel.send(AlarmEditorEvent.Rejected(result.reason))
                else -> Unit
            }
        }
    }

    private fun updateDraft(transform: (Alarm) -> Alarm) = _uiState.update { it.copy(draft = transform(it.draft)) }

    companion object {
        const val ARG_ALARM_ID = "alarmId"
    }
}
