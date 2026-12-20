package de.urbalarm.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
    val onUseCurrentLocation: () -> Unit = {},
    val onEnterAddress: () -> Unit = {},
    val onClearHome: () -> Unit = {},
    val onFixLocationPermission: () -> Unit = {},
    val onOpenSetup: () -> Unit = {},
    val onExportBackup: () -> Unit = {},
    val onImportBackup: () -> Unit = {},
    val onOpenLicenses: () -> Unit = {},
)

@Composable
fun SettingsContent(
    state: SettingsUiState,
    actions: SettingsActions,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    AppScreenScaffold(title = stringResource(R.string.nav_settings), snackbarHostState = snackbarHostState) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(Dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.listItemSpacing),
        ) {
            item {
                InfoCard(
                    icon = Icons.Outlined.Checklist,
                    text = stringResource(R.string.setup_open_hint),
                    actionLabel = stringResource(R.string.setup_open),
                    onAction = actions.onOpenSetup,
                )
            }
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
            item { Text(stringResource(R.string.home_section), style = MaterialTheme.typography.titleMedium) }
            item { HomeSection(state, actions) }
            item { Text(stringResource(R.string.backup_section), style = MaterialTheme.typography.titleMedium) }
            item { BackupSection(actions) }
            item {
                InfoCard(
                    icon = Icons.Outlined.Gavel,
                    text = stringResource(R.string.licenses_settings_hint),
                    actionLabel = stringResource(R.string.licenses_title),
                    onAction = actions.onOpenLicenses,
                )
            }
        }
    }
}
