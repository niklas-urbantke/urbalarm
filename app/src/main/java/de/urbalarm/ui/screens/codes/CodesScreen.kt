package de.urbalarm.ui.screens.codes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.EmptyState

@Composable
fun CodesScreen() {
    EmptyState(
        icon = Icons.Outlined.QrCode2,
        title = stringResource(R.string.codes_empty_title),
        message = stringResource(R.string.codes_empty_message),
    )
}
