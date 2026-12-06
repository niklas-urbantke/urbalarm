package de.urbalarm.ui.screens.alarms

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R

@Composable
internal fun TrialDialog(onNow: () -> Unit, onDelayed: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.alarm_trial)) },
        text = { Text(stringResource(R.string.alarm_trial_message)) },
        confirmButton = { TextButton(onClick = onNow) { Text(stringResource(R.string.alarm_trial_now)) } },
        dismissButton = { TextButton(onClick = onDelayed) { Text(stringResource(R.string.alarm_trial_delayed)) } },
    )
}
