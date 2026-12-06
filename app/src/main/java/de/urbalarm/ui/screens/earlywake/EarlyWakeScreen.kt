package de.urbalarm.ui.screens.earlywake

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

@Composable
fun EarlyWakeScreen(onClose: () -> Unit, viewModel: EarlyWakeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.step) {
        if (state.step == EarlyWakeStep.Done || state.step == EarlyWakeStep.NotAllowed) {
            delay(CLOSE_DELAY_MS)
            onClose()
        }
    }

    EarlyWakeContent(
        state = state,
        actions = EarlyWakeActions(
            onBack = onClose,
            onDigit = viewModel::appendDigit,
            onDeleteDigit = viewModel::deleteDigit,
            onTextChange = viewModel::setText,
            onSubmit = viewModel::submit,
        ),
    )
}

private const val CLOSE_DELAY_MS = 2_500L
