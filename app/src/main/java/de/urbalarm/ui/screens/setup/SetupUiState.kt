package de.urbalarm.ui.screens.setup

import de.urbalarm.setup.SetupItem

data class SetupUiState(
    val status: Map<SetupItem, Boolean> = emptyMap(),
) {
    val requiredDone: Boolean get() = status.isNotEmpty() && SetupItem.entries.filterNot { it.isOptional }.all { status[it] == true }
}

enum class SetupEvent { OpenRinging, TrialScheduled, NotEnoughStations, RunAlreadyActive, Finished }
