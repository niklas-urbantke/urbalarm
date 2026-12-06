package de.urbalarm.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.data.backup.BackupCodec
import de.urbalarm.ui.theme.Dimens

// Passwort für das Backup. Beim Exportieren muss es zweimal eingegeben werden.
@Composable
internal fun BackupPasswordDialog(forExport: Boolean, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    val password = rememberTextFieldState()
    val repeat = rememberTextFieldState()
    val entered = password.text.toString()
    val longEnough = entered.length >= BackupCodec.MIN_PASSWORD_LENGTH
    val isValid = longEnough && (!forExport || entered == repeat.text.toString())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (forExport) R.string.backup_export else R.string.backup_import)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceM)) {
                Text(
                    if (forExport) {
                        pluralStringResource(R.plurals.backup_password_hint_export, BackupCodec.MIN_PASSWORD_LENGTH, BackupCodec.MIN_PASSWORD_LENGTH)
                    } else {
                        stringResource(R.string.backup_password_hint_import)
                    },
                )
                PasswordField(password, stringResource(R.string.backup_password))
                if (forExport) PasswordField(repeat, stringResource(R.string.backup_password_repeat))
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(entered) }, enabled = isValid) { Text(stringResource(R.string.early_wake_submit)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun PasswordField(state: TextFieldState, label: String) {
    OutlinedSecureTextField(state = state, label = { Text(label) })
}
