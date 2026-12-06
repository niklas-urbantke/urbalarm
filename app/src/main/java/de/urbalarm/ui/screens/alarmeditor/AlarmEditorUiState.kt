package de.urbalarm.ui.screens.alarmeditor

import de.urbalarm.domain.lock.EditDecision
import de.urbalarm.domain.model.Alarm
import java.time.LocalTime

data class AlarmEditorUiState(
    val draft: Alarm = Alarm(time = DEFAULT_TIME),
    val isLoading: Boolean = true,
    // Der gespeicherte Alarm ist in seiner Sperrfrist
    val isLocked: Boolean = false,
    val soundTitle: String? = null,
) {
    val canDelete: Boolean get() = !draft.isNew && !isLocked

    companion object {
        val DEFAULT_TIME: LocalTime = LocalTime.of(6, 30)
    }
}

sealed interface AlarmEditorEvent {
    data object Saved : AlarmEditorEvent
    data object Deleted : AlarmEditorEvent
    data class Rejected(val reason: EditDecision.Reason) : AlarmEditorEvent
    data object NotEnoughStations : AlarmEditorEvent
}
