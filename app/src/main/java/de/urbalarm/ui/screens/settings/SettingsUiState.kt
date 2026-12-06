package de.urbalarm.ui.screens.settings

import de.urbalarm.setup.Protection

data class SettingsUiState(
    val protections: Map<Protection, Boolean> = emptyMap(),
) {
    val allActive: Boolean get() = protections.isNotEmpty() && protections.values.all { it }
}
