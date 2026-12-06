package de.urbalarm.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import de.urbalarm.ui.theme.Dimens

enum class InfoTone { Info, Warning }

// Hinweiskarte mit Icon und Text, zum Beispiel für Sperrfrist oder fehlende Orte.
@Composable
fun InfoCard(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    tone: InfoTone = InfoTone.Info,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Card(modifier = modifier.fillMaxWidth(), colors = colorsFor(tone)) {
        Column(modifier = Modifier.padding(Dimens.cardPadding)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceM),
            ) {
                Icon(icon, contentDescription = null)
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
            actionLabel?.let {
                TextButton(
                    onClick = onAction,
                    colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current),
                    modifier = Modifier.align(Alignment.End),
                ) { Text(it) }
            }
        }
    }
}

@Composable
private fun colorsFor(tone: InfoTone): CardColors = when (tone) {
    InfoTone.Info -> CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )
    InfoTone.Warning -> CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    )
}
