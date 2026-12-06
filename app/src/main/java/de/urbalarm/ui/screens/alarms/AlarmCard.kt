package de.urbalarm.ui.screens.alarms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.format.daysSummary
import de.urbalarm.ui.format.formatCountdown
import de.urbalarm.ui.format.formatTime
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

@Composable
internal fun AlarmCard(
    item: AlarmItem,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onEarlyWake: () -> Unit,
) {
    val alarm = item.alarm
    val contentColor = if (alarm.isEnabled) MaterialTheme.colorScheme.onSurface else UrbalarmTheme.extendedColors.mutedContent
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(contentColor = contentColor),
    ) {
        Row(
            modifier = Modifier.padding(Dimens.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
                Text(formatTime(alarm.time), style = MaterialTheme.typography.displayMedium)
                Text(daysSummary(alarm.days), style = MaterialTheme.typography.bodyLarge)
                item.untilNext?.let {
                    Text(
                        text = stringResource(R.string.alarm_rings_in, formatCountdown(it)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = UrbalarmTheme.extendedColors.mutedContent,
                    )
                }
                if (item.isLocked) LockBadge()
                if (item.canEarlyWake) {
                    TextButton(onClick = onEarlyWake) { Text(stringResource(R.string.early_wake_action)) }
                }
            }
            // In der Sperrfrist lässt sich ein aktiver Alarm nicht ausschalten
            Switch(
                checked = alarm.isEnabled,
                onCheckedChange = onToggle,
                enabled = !(item.isLocked && alarm.isEnabled),
            )
        }
    }
}

@Composable
private fun LockBadge() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
        Icon(
            Icons.Outlined.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(Dimens.iconS),
        )
        Text(stringResource(R.string.alarm_locked_badge), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}
