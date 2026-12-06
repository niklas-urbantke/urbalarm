package de.urbalarm.ui.screens.alarmeditor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.InfoCard
import de.urbalarm.ui.components.InfoTone
import de.urbalarm.ui.format.lockWindowLabel
import de.urbalarm.ui.theme.Dimens
import java.time.DayOfWeek
import java.time.LocalTime

data class AlarmEditorActions(
    val onBack: () -> Unit = {},
    val onSave: () -> Unit = {},
    val onDelete: () -> Unit = {},
    val onTimeChange: (LocalTime) -> Unit = {},
    val onToggleDay: (DayOfWeek) -> Unit = {},
    val onLockWindowChange: (Int) -> Unit = {},
    val onPickSound: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditorContent(
    state: AlarmEditorUiState,
    actions: AlarmEditorActions,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val title = if (state.draft.isNew) R.string.alarm_editor_new else R.string.alarm_editor_edit
    AppScreenScaffold(
        title = stringResource(title),
        snackbarHostState = snackbarHostState,
        navigationIcon = {
            IconButton(onClick = actions.onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
        actions = {
            TextButton(onClick = actions.onSave, enabled = !state.isLoading) { Text(stringResource(R.string.action_save)) }
        },
    ) { padding ->
        if (state.isLoading) return@AppScreenScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceL),
        ) {
            if (state.isLocked) {
                InfoCard(icon = Icons.Outlined.Lock, text = stringResource(R.string.alarm_editor_locked), tone = InfoTone.Warning)
            }

            // Der Picker hält seinen eigenen Zustand, Änderungen gehen per snapshotFlow ans ViewModel
            val pickerState = rememberTimePickerState(state.draft.time.hour, state.draft.time.minute, is24Hour = true)
            LaunchedEffect(pickerState) {
                snapshotFlow { LocalTime.of(pickerState.hour, pickerState.minute) }.collect(actions.onTimeChange)
            }
            TimePicker(state = pickerState, modifier = Modifier.align(Alignment.CenterHorizontally))

            Section(title = stringResource(R.string.alarm_editor_days), hint = stringResource(R.string.alarm_editor_days_hint)) {
                DaySelector(selected = state.draft.days, onToggle = actions.onToggleDay)
            }

            Section(
                title = stringResource(R.string.alarm_editor_lock_title, lockWindowLabel(state.draft.lockWindowHours)),
                hint = stringResource(R.string.alarm_editor_lock_hint),
            ) {
                LockWindowSelector(selectedHours = state.draft.lockWindowHours, onSelect = actions.onLockWindowChange)
            }

            SoundRow(soundTitle = state.soundTitle, onClick = actions.onPickSound)

            if (!state.draft.isNew) {
                OutlinedButton(
                    onClick = actions.onDelete,
                    enabled = state.canDelete,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.alarm_editor_delete)) }
            }
        }
    }
}

@Composable
private fun Section(title: String, hint: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}
