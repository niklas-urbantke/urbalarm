package de.urbalarm.ui.screens.codes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.QrImage
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

// Großansicht eines Codes, zum Beispiel um ihn mit einem anderen Gerät zu testen.
@Composable
internal fun QrCodeDialog(
    title: String,
    payload: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                QrImage(
                    payload = payload,
                    contentDescription = title,
                    modifier = Modifier
                        .background(UrbalarmTheme.extendedColors.qrBackground, MaterialTheme.shapes.small)
                        .padding(Dimens.spaceS)
                        .size(Dimens.qrPreviewSize),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
        },
    )
}
