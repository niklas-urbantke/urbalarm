package de.urbalarm.ui.screens.alarms

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.urbalarm.R
import de.urbalarm.domain.model.Alarm
import de.urbalarm.setup.SystemSettings
import de.urbalarm.ui.ringing.RingingActivity

@Composable
fun AlarmListScreen(
    onOpenEditor: (alarmId: Long) -> Unit,
    onEarlyWake: (alarmId: Long) -> Unit,
    viewModel: AlarmListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val message = when (event) {
                AlarmListEvent.OpenRinging -> {
                    context.startActivity(RingingActivity.intent(context))
                    null
                }
                AlarmListEvent.ToggleBlockedByLock -> R.string.alarm_error_disabled
                AlarmListEvent.NotEnoughStations -> R.string.alarm_error_stations
                AlarmListEvent.RunAlreadyActive -> R.string.alarm_error_run_active
                AlarmListEvent.TrialScheduled -> R.string.alarm_trial_scheduled
            }
            message?.let { snackbarHostState.showSnackbar(resources.getString(it)) }
        }
    }

    LifecycleResumeEffect(viewModel) {
        viewModel.refreshPermissions()
        onPauseOrDispose { }
    }

    AlarmListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        actions = AlarmListActions(
            onAdd = { onOpenEditor(Alarm.NEW_ID) },
            onOpen = onOpenEditor,
            onToggle = viewModel::setEnabled,
            onTrial = viewModel::startTrial,
            onTrialDelayed = viewModel::scheduleTrial,
            onFixFullScreen = { context.startActivity(SystemSettings.fullScreenIntentSettings(context)) },
            onFixOverlay = { context.startActivity(SystemSettings.overlaySettings(context)) },
            onEarlyWake = onEarlyWake,
        ),
    )
}
