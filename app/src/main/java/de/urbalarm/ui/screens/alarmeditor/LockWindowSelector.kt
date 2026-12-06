package de.urbalarm.ui.screens.alarmeditor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.theme.Dimens

// Feste Stufen statt Schieberegler, das lässt sich auch im Halbschlaf treffen
private val LOCK_WINDOW_STEPS = listOf(0, 2, 4, 6, 8, 10, 12)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LockWindowSelector(selectedHours: Int, onSelect: (Int) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
    ) {
        LOCK_WINDOW_STEPS.forEach { hours ->
            FilterChip(
                selected = hours == selectedHours,
                onClick = { onSelect(hours) },
                label = { Text(stringResource(R.string.alarm_lock_step, hours)) },
            )
        }
    }
}
