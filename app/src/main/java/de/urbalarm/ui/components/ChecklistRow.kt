package de.urbalarm.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

// Eine Zeile mit Status, Erklärung und Knopf, für Einrichtung und Schutz-Übersicht.
// Offene Pflichtpunkte sind rot, offene optionale Punkte nur grau markiert.
@Composable
fun ChecklistRow(
    title: String,
    description: String,
    isDone: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    isOptional: Boolean = false,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
        Row(
            modifier = Modifier.padding(Dimens.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceM),
        ) {
            Icon(
                imageVector = when {
                    isDone -> Icons.Outlined.CheckCircle
                    isOptional -> Icons.Outlined.RadioButtonUnchecked
                    else -> Icons.Outlined.ErrorOutline
                },
                contentDescription = null,
                tint = when {
                    isDone -> UrbalarmTheme.extendedColors.success
                    isOptional -> UrbalarmTheme.extendedColors.mutedContent
                    else -> MaterialTheme.colorScheme.error
                },
            )
            // Knopf unter dem Text, damit lange deutsche Wörter nicht mitten drin umbrechen
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = UrbalarmTheme.extendedColors.mutedContent)
                if (!isDone) {
                    OutlinedButton(onClick = onAction) { Text(actionLabel) }
                }
            }
        }
    }
}
