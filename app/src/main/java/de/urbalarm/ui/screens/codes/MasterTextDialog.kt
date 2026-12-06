package de.urbalarm.ui.screens.codes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import de.urbalarm.R
import de.urbalarm.domain.model.MasterCodeRules
import de.urbalarm.ui.theme.Dimens

// Eigener Text für den Master-Code. Er landet nur auf dem Gerät und im gedruckten QR-Code.
@Composable
internal fun MasterTextDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    val isValid = MasterCodeRules.isValid(text)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.codes_master_set_text_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceM)) {
                Text(pluralStringResource(R.plurals.codes_master_set_text_message, MasterCodeRules.MIN_LENGTH, MasterCodeRules.MIN_LENGTH))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filterNot { c -> c == '\n' || c == '\r' }.take(MasterCodeRules.MAX_LENGTH) },
                    label = { Text(stringResource(R.string.codes_master_set_text_label)) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }, enabled = isValid) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
