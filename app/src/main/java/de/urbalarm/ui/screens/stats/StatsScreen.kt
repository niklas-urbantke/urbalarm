package de.urbalarm.ui.screens.stats

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.EmptyState

@Composable
fun StatsScreen() {
    AppScreenScaffold(title = stringResource(R.string.nav_stats)) { padding ->
        EmptyState(
            icon = Icons.Outlined.BarChart,
            title = stringResource(R.string.stats_empty_title),
            message = stringResource(R.string.stats_empty_message),
            modifier = Modifier.padding(padding),
        )
    }
}
