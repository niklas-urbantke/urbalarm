package de.urbalarm.ui.screens.alarms

import de.urbalarm.domain.model.Alarm
import java.time.Duration

data class AlarmItem(
    val alarm: Alarm,
    val untilNext: Duration?,
    val isLocked: Boolean,
)

data class AlarmListUiState(
    val items: List<AlarmItem> = emptyList(),
    val hasEnoughStations: Boolean = true,
    // Ohne Vollbild-Erlaubnis erscheint der Alarm nicht über dem Sperrbildschirm
    val canShowFullScreen: Boolean = true,
    // Ohne "Über anderen Apps einblenden" kann sich der Klingel-Bildschirm nicht zurückholen
    val canRelaunch: Boolean = true,
    val isLoading: Boolean = true,
)

enum class AlarmListEvent { ToggleBlockedByLock, NotEnoughStations, OpenRinging, RunAlreadyActive, TrialScheduled }
