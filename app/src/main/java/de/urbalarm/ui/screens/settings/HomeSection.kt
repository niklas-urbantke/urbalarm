package de.urbalarm.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.InfoCard
import de.urbalarm.ui.components.InfoTone
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HomeSection(state: SettingsUiState, actions: SettingsActions) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
        Column(modifier = Modifier.padding(Dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
            Text(stringResource(R.string.home_title), style = MaterialTheme.typography.titleMedium)
            Text(homeText(state), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.home_explanation), style = MaterialTheme.typography.bodyMedium, color = UrbalarmTheme.extendedColors.mutedContent)
            if (state.isLocating) {
                CircularProgressIndicator()
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
                    OutlinedButton(onClick = actions.onUseCurrentLocation, enabled = !state.homeLocked) {
                        Text(stringResource(R.string.home_use_current))
                    }
                    OutlinedButton(onClick = actions.onEnterAddress, enabled = !state.homeLocked) {
                        Text(stringResource(R.string.home_enter_address))
                    }
                    if (state.home != null) {
                        TextButton(onClick = actions.onClearHome, enabled = !state.homeLocked) { Text(stringResource(R.string.home_clear)) }
                    }
                }
            }
        }
    }
    if (state.homeLocked) {
        InfoCard(icon = Icons.Outlined.Lock, text = stringResource(R.string.home_locked), tone = InfoTone.Warning)
    }
    if (state.home != null && state.locationAccess != LocationAccess.Always) {
        InfoCard(
            icon = Icons.Outlined.LocationOff,
            text = stringResource(if (state.locationAccess == LocationAccess.None) R.string.home_permission_none else R.string.home_permission_background),
            tone = InfoTone.Warning,
            actionLabel = stringResource(R.string.alarm_fullscreen_fix),
            onAction = actions.onFixLocationPermission,
        )
    }
}

@Composable
private fun homeText(state: SettingsUiState): String {
    val home = state.home ?: return stringResource(R.string.home_not_set)
    return home.label.ifBlank { stringResource(R.string.home_coordinates, home.point.latitude, home.point.longitude) }
}
