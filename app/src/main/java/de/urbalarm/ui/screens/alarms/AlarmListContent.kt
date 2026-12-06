package de.urbalarm.ui.screens.alarms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.EmptyState
import de.urbalarm.ui.components.InfoCard
import de.urbalarm.ui.components.InfoTone
import de.urbalarm.ui.theme.Dimens

data class AlarmListActions(
    val onAdd: () -> Unit = {},
    val onOpen: (id: Long) -> Unit = {},
    val onToggle: (id: Long, enabled: Boolean) -> Unit = { _, _ -> },
    val onTrial: () -> Unit = {},
    val onTrialDelayed: () -> Unit = {},
    val onFixFullScreen: () -> Unit = {},
    val onFixOverlay: () -> Unit = {},
    val onEarlyWake: (id: Long) -> Unit = {},
)

@Composable
fun AlarmListContent(
    state: AlarmListUiState,
    actions: AlarmListActions,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var showTrialDialog by remember { mutableStateOf(false) }
    if (showTrialDialog) {
        TrialDialog(
            onNow = { showTrialDialog = false; actions.onTrial() },
            onDelayed = { showTrialDialog = false; actions.onTrialDelayed() },
            onDismiss = { showTrialDialog = false },
        )
    }

    AppScreenScaffold(
        title = stringResource(R.string.nav_alarms),
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = { showTrialDialog = true }, enabled = state.hasEnoughStations) {
                Icon(Icons.Outlined.PlayCircle, contentDescription = stringResource(R.string.alarm_trial))
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = actions.onAdd,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.alarm_add)) },
            )
        },
    ) { padding ->
        if (!state.isLoading && state.items.isEmpty() && state.hasEnoughStations && state.canShowFullScreen && state.canRelaunch) {
            EmptyState(
                icon = Icons.Outlined.Alarm,
                title = stringResource(R.string.alarms_empty_title),
                message = stringResource(R.string.alarms_empty_message),
                modifier = Modifier.padding(padding),
            )
            return@AppScreenScaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(
                start = Dimens.screenPadding,
                end = Dimens.screenPadding,
                top = Dimens.spaceS,
                bottom = Dimens.fabClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.listItemSpacing),
        ) {
            if (!state.canShowFullScreen) {
                item {
                    InfoCard(
                        icon = Icons.Outlined.Warning,
                        text = stringResource(R.string.alarm_fullscreen_missing),
                        tone = InfoTone.Warning,
                        actionLabel = stringResource(R.string.alarm_fullscreen_fix),
                        onAction = actions.onFixFullScreen,
                    )
                }
            }
            if (!state.canRelaunch) {
                item {
                    InfoCard(
                        icon = Icons.Outlined.Warning,
                        text = stringResource(R.string.alarm_overlay_missing),
                        tone = InfoTone.Warning,
                        actionLabel = stringResource(R.string.alarm_fullscreen_fix),
                        onAction = actions.onFixOverlay,
                    )
                }
            }
            if (!state.isLoading && !state.hasEnoughStations) {
                item {
                    InfoCard(icon = Icons.Outlined.QrCode2, text = stringResource(R.string.alarm_needs_stations), tone = InfoTone.Warning)
                }
            }
            items(state.items, key = { it.alarm.id }) { item ->
                AlarmCard(
                    item = item,
                    onClick = { actions.onOpen(item.alarm.id) },
                    onToggle = { actions.onToggle(item.alarm.id, it) },
                    onEarlyWake = { actions.onEarlyWake(item.alarm.id) },
                )
            }
        }
    }
}
