package de.urbalarm.ui.screens.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.EmptyState
import de.urbalarm.ui.format.formatMinutes
import de.urbalarm.ui.theme.Dimens

@Composable
fun StatsContent(state: StatsUiState) {
    AppScreenScaffold(title = stringResource(R.string.nav_stats)) { padding ->
        val summary = state.summary
        if (summary == null) {
            if (!state.isLoading) {
                EmptyState(
                    icon = Icons.Outlined.BarChart,
                    title = stringResource(R.string.stats_empty_title),
                    message = stringResource(R.string.stats_empty_message),
                    modifier = Modifier.padding(padding),
                )
            }
            return@AppScreenScaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(Dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.listItemSpacing),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.listItemSpacing)) {
                    StatTile(summary.streaks.current.toString(), stringResource(R.string.stats_current_streak), Modifier.weight(1f))
                    StatTile(summary.streaks.best.toString(), stringResource(R.string.stats_best_streak), Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.listItemSpacing)) {
                    StatTile(
                        summary.averageDuration?.let { formatMinutes(it) } ?: stringResource(R.string.stats_no_value),
                        stringResource(R.string.stats_average_duration),
                        Modifier.weight(1f),
                    )
                    StatTile(summary.totalPenalties.toString(), stringResource(R.string.stats_total_penalties), Modifier.weight(1f))
                }
            }
            item { Text(stringResource(R.string.stats_recent), style = MaterialTheme.typography.titleMedium) }
            items(state.recent, key = { it.id }) { record ->
                MorningRow(record)
                HorizontalDivider()
            }
        }
    }
}
