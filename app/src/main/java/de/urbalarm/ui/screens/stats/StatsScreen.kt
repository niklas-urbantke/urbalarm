package de.urbalarm.ui.screens.stats

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.EmptyState

@Composable
fun StatsScreen() {
    EmptyState(
        icon = Icons.Outlined.BarChart,
        title = stringResource(R.string.stats_empty_title),
        message = stringResource(R.string.stats_empty_message),
    )
}
