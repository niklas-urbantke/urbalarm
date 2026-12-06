package de.urbalarm.ui.screens.alarms

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.urbalarm.R
import de.urbalarm.domain.model.Alarm

@Composable
fun AlarmListScreen(onOpenEditor: (alarmId: Long) -> Unit, viewModel: AlarmListViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val message = when (event) {
                AlarmListEvent.ToggleBlockedByLock -> R.string.alarm_error_disabled
                AlarmListEvent.NotEnoughStations -> R.string.alarm_error_stations
            }
            snackbarHostState.showSnackbar(resources.getString(message))
        }
    }

    AlarmListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        actions = AlarmListActions(
            onAdd = { onOpenEditor(Alarm.NEW_ID) },
            onOpen = onOpenEditor,
            onToggle = viewModel::setEnabled,
        ),
    )
}
