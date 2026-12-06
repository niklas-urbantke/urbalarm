package de.urbalarm.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.domain.stats.MorningRecord
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// "4:12 min"
@Composable
fun formatMinutes(duration: Duration): String =
    stringResource(R.string.stats_duration, duration.toMinutes(), duration.seconds % SECONDS_PER_MINUTE)

// "Mo., 07.12."
@Composable
fun formatDay(instant: Instant): String {
    val locale = LocalConfiguration.current.locales[0]
    return instant.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("EEE, dd.MM.", locale))
}

@Composable
fun outcomeLabel(outcome: MorningRecord.Outcome): String = stringResource(
    when (outcome) {
        MorningRecord.Outcome.Completed -> R.string.stats_outcome_completed
        MorningRecord.Outcome.EmergencyExit -> R.string.stats_outcome_emergency
        MorningRecord.Outcome.EarlyWake -> R.string.stats_outcome_early
        MorningRecord.Outcome.Away -> R.string.stats_outcome_away
    },
)

private const val SECONDS_PER_MINUTE = 60
