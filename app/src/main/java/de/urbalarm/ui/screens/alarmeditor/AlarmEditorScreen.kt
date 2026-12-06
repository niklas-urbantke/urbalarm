package de.urbalarm.ui.screens.alarmeditor

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.core.content.IntentCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.urbalarm.R
import de.urbalarm.domain.lock.EditDecision

@Composable
fun AlarmEditorScreen(onClose: () -> Unit, viewModel: AlarmEditorViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    val soundPicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.let { IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java) }
        if (result.resultCode == Activity.RESULT_OK) viewModel.setSound(uri?.toString())
    }
    val pickerTitle = stringResource(R.string.alarm_editor_sound)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AlarmEditorEvent.Saved, AlarmEditorEvent.Deleted -> onClose()
                is AlarmEditorEvent.Rejected -> snackbarHostState.showSnackbar(resources.getString(rejectionMessage(event.reason)))
                AlarmEditorEvent.NotEnoughStations -> snackbarHostState.showSnackbar(resources.getString(R.string.alarm_error_stations))
            }
        }
    }

    AlarmEditorContent(
        state = state,
        snackbarHostState = snackbarHostState,
        actions = AlarmEditorActions(
            onBack = onClose,
            onSave = viewModel::save,
            onDelete = viewModel::delete,
            onTimeChange = viewModel::setTime,
            onToggleDay = viewModel::toggleDay,
            onLockWindowChange = viewModel::setLockWindow,
            onPickSound = {
                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, pickerTitle)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, state.draft.soundUri?.let(Uri::parse))
                soundPicker.launch(intent)
            },
        ),
    )
}

private fun rejectionMessage(reason: EditDecision.Reason): Int = when (reason) {
    EditDecision.Reason.Later -> R.string.alarm_error_later
    EditDecision.Reason.Disabled -> R.string.alarm_error_disabled
    EditDecision.Reason.LockWindowShortened -> R.string.alarm_error_lock_shortened
}
