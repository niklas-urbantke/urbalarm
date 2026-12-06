package de.urbalarm.ui.screens.alarms

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.EmptyState

@Composable
fun AlarmListScreen() {
    AppScreenScaffold(title = stringResource(R.string.nav_alarms)) { padding ->
        EmptyState(
            icon = Icons.Outlined.Alarm,
            title = stringResource(R.string.alarms_empty_title),
            message = stringResource(R.string.alarms_empty_message),
            modifier = Modifier.padding(padding),
        )
    }
}
