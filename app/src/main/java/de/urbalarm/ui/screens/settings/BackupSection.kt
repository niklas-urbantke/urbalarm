package de.urbalarm.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BackupSection(actions: SettingsActions) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
        Column(modifier = Modifier.padding(Dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
            Text(stringResource(R.string.backup_explanation), style = MaterialTheme.typography.bodyMedium, color = UrbalarmTheme.extendedColors.mutedContent)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
                OutlinedButton(onClick = actions.onExportBackup) { Text(stringResource(R.string.backup_export)) }
                OutlinedButton(onClick = actions.onImportBackup) { Text(stringResource(R.string.backup_import)) }
            }
        }
    }
}
