package de.urbalarm.ui.screens.settings

import de.urbalarm.domain.location.HomeLocation
import de.urbalarm.setup.Protection

enum class LocationAccess { None, WhileInUse, Always }

data class SettingsUiState(
    val protections: Map<Protection, Boolean> = emptyMap(),
    val home: HomeLocation? = null,
    // In der Sperrfrist lässt sich Zuhause nicht ändern
    val homeLocked: Boolean = false,
    val locationAccess: LocationAccess = LocationAccess.None,
    val isLocating: Boolean = false,
) {
    val allActive: Boolean get() = protections.isNotEmpty() && protections.values.all { it }
}
