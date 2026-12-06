package de.urbalarm.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.setup.Protection
import de.urbalarm.ui.components.ChecklistRow

@Composable
internal fun ProtectionRow(protection: Protection, isActive: Boolean, onSetup: () -> Unit) {
    ChecklistRow(
        title = stringResource(protection.titleRes()),
        description = stringResource(protection.descriptionRes()),
        isDone = isActive,
        actionLabel = stringResource(R.string.protection_setup),
        onAction = onSetup,
    )
}

internal fun Protection.titleRes(): Int = when (this) {
    Protection.FullScreen -> R.string.protection_fullscreen_title
    Protection.Overlay -> R.string.protection_overlay_title
    Protection.Accessibility -> R.string.protection_accessibility_title
    Protection.DeviceAdmin -> R.string.protection_admin_title
}

internal fun Protection.descriptionRes(): Int = when (this) {
    Protection.FullScreen -> R.string.protection_fullscreen_description
    Protection.Overlay -> R.string.protection_overlay_description
    Protection.Accessibility -> R.string.protection_accessibility_description
    Protection.DeviceAdmin -> R.string.protection_admin_description
}
