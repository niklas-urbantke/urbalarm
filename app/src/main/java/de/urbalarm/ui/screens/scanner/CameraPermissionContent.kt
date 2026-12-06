package de.urbalarm.ui.screens.scanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.EmptyState
import de.urbalarm.ui.theme.Dimens

@Composable
internal fun CameraPermissionContent(onRequest: () -> Unit, onBack: () -> Unit) {
    AppScreenScaffold(
        title = stringResource(R.string.scanner_title_test),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceM, Alignment.CenterVertically),
        ) {
            EmptyState(
                icon = Icons.Outlined.NoPhotography,
                title = stringResource(R.string.scanner_permission_title),
                message = stringResource(R.string.scanner_permission_message),
                modifier = Modifier.weight(1f),
            )
            Button(onClick = onRequest, modifier = Modifier.padding(bottom = Dimens.spaceXxl)) {
                Text(stringResource(R.string.scanner_permission_button))
            }
        }
    }
}
