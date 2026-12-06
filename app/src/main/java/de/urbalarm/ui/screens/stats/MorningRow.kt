package de.urbalarm.ui.screens.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import de.urbalarm.R
import de.urbalarm.domain.stats.MorningRecord
import de.urbalarm.ui.format.formatDay
import de.urbalarm.ui.format.formatMinutes
import de.urbalarm.ui.format.outcomeLabel
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

@Composable
internal fun MorningRow(record: MorningRecord) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.spaceS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceM),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(formatDay(record.startedAt), style = MaterialTheme.typography.titleMedium)
            Text(outcomeText(record), style = MaterialTheme.typography.bodyMedium, color = outcomeColor(record.outcome))
        }
        if (record.outcome == MorningRecord.Outcome.Completed || record.outcome == MorningRecord.Outcome.EmergencyExit) {
            Text(formatMinutes(record.duration), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun outcomeText(record: MorningRecord): String {
    val base = outcomeLabel(record.outcome)
    if (record.penalties == 0) return base
    return "$base, " + pluralStringResource(R.plurals.stats_penalties, record.penalties, record.penalties)
}

@Composable
private fun outcomeColor(outcome: MorningRecord.Outcome) = when (outcome) {
    MorningRecord.Outcome.Completed, MorningRecord.Outcome.EarlyWake -> UrbalarmTheme.extendedColors.success
    MorningRecord.Outcome.EmergencyExit -> MaterialTheme.colorScheme.error
    MorningRecord.Outcome.Away -> UrbalarmTheme.extendedColors.mutedContent
}
