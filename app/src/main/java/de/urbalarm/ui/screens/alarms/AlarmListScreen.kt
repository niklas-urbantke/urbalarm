package de.urbalarm.ui.screens.alarms

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.EmptyState

@Composable
fun AlarmListScreen() {
    EmptyState(
        icon = Icons.Outlined.Alarm,
        title = stringResource(R.string.alarms_empty_title),
        message = stringResource(R.string.alarms_empty_message),
    )
}
