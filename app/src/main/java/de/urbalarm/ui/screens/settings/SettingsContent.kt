package de.urbalarm.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.setup.Protection
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.InfoCard
import de.urbalarm.ui.theme.Dimens

data class SettingsActions(
    val onSetup: (Protection) -> Unit = {},
    val onOpenAppDetails: () -> Unit = {},
)

@Composable
fun SettingsContent(state: SettingsUiState, actions: SettingsActions) {
    AppScreenScaffold(title = stringResource(R.string.nav_settings)) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(Dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.listItemSpacing),
        ) {
            item { Text(stringResource(R.string.protection_section), style = MaterialTheme.typography.titleMedium) }
            if (state.allActive) {
                item { InfoCard(icon = Icons.Outlined.Shield, text = stringResource(R.string.protection_all_active)) }
            }
            items(Protection.entries) { protection ->
                ProtectionRow(
                    protection = protection,
                    isActive = state.protections[protection] == true,
                    onSetup = { actions.onSetup(protection) },
                )
            }
            if (state.protections[Protection.Accessibility] == false) {
                item {
                    InfoCard(
                        icon = Icons.Outlined.Info,
                        text = stringResource(R.string.protection_restricted_hint),
                        actionLabel = stringResource(R.string.protection_open_app_details),
                        onAction = actions.onOpenAppDetails,
                    )
                }
            }
        }
    }
}
