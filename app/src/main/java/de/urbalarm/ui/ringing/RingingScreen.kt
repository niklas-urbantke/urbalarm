package de.urbalarm.ui.ringing

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.urbalarm.ui.screens.scanner.CameraPreview
import kotlinx.coroutines.delay

@Composable
fun RingingScreen(onFinished: () -> Unit, viewModel: RingingViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var hasCamera by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasCamera = it }

    LaunchedEffect(Unit) {
        if (!hasCamera) permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    // Nach dem Ende und in der Wartezeit vor dem Wach-Check schließt sich der Bildschirm selbst
    LaunchedEffect(state.stage::class) {
        if (state.stage is RingingStage.Finished || state.stage is RingingStage.WakeCheckPending) {
            delay(FINISHED_CLOSE_DELAY_MS)
            onFinished()
        }
    }

    RingingContent(
        state = state,
        actions = RingingActions(
            onCancelTrial = viewModel::cancelTrial,
            onDigit = viewModel::appendDigit,
            onDeleteDigit = viewModel::deleteDigit,
            onSubmitAnswer = viewModel::submitAnswer,
        ),
        cameraContent = {
            if (hasCamera) CameraPreview(listener = viewModel, modifier = Modifier.fillMaxSize())
        },
    )
}

private const val FINISHED_CLOSE_DELAY_MS = 3_000L
