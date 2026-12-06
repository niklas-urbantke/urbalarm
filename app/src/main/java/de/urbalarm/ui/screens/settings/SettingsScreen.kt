package de.urbalarm.ui.screens.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.EmptyState

@Composable
fun SettingsScreen() {
    AppScreenScaffold(title = stringResource(R.string.nav_settings)) { padding ->
        EmptyState(
            icon = Icons.Outlined.Settings,
            title = stringResource(R.string.settings_empty_title),
            message = stringResource(R.string.settings_empty_message),
            modifier = Modifier.padding(padding),
        )
    }
}
