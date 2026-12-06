package de.urbalarm.ui.screens.setup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import de.urbalarm.setup.SetupAction
import de.urbalarm.setup.SystemSettings
import de.urbalarm.ui.ringing.RingingActivity

@Composable
fun SetupScreen(
    onOpenCodes: () -> Unit,
    onOpenCalibration: () -> Unit,
    onFinished: () -> Unit,
    viewModel: SetupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { viewModel.refresh() }

    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val message = when (event) {
                SetupEvent.OpenRinging -> {
                    context.startActivity(RingingActivity.intent(context))
                    null
                }
                SetupEvent.Finished -> {
                    onFinished()
                    null
                }
                SetupEvent.TrialScheduled -> R.string.alarm_trial_scheduled
                SetupEvent.NotEnoughStations -> R.string.alarm_error_stations
                SetupEvent.RunAlreadyActive -> R.string.alarm_error_run_active
            }
            message?.let { snackbarHostState.showSnackbar(resources.getString(it)) }
        }
    }

    SetupContent(
        state = state,
        snackbarHostState = snackbarHostState,
        actions = SetupActions(
            onItem = { item ->
                when (val action = viewModel.action(item)) {
                    is SetupAction.RequestPermission -> permissionLauncher.launch(action.permission)
                    is SetupAction.OpenSystemScreen -> context.startActivity(action.intent)
                    SetupAction.OpenCodes -> onOpenCodes()
                    SetupAction.OpenCalibration -> onOpenCalibration()
                }
            },
            onOpenAppDetails = { context.startActivity(SystemSettings.appDetails(context)) },
            onTrialNow = viewModel::startTrial,
            onTrialDelayed = viewModel::scheduleTrial,
            onFinish = viewModel::finish,
        ),
    )
}
