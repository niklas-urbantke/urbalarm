package de.urbalarm.ui.screens.codes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.theme.Dimens

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MasterCodeCard(
    onShow: () -> Unit,
    onRegenerate: () -> Unit,
    onSetText: () -> Unit,
    onPrint: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS),
            ) {
                Icon(Icons.Outlined.Key, contentDescription = null)
                Text(stringResource(R.string.codes_master_title), style = MaterialTheme.typography.titleLarge)
            }
            Text(stringResource(R.string.codes_master_description), style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
                OutlinedButton(onClick = onShow) { Text(stringResource(R.string.codes_menu_show)) }
                TextButton(onClick = onPrint) { Text(stringResource(R.string.codes_print_single)) }
                TextButton(onClick = onSetText) { Text(stringResource(R.string.codes_master_set_text)) }
                TextButton(onClick = onRegenerate) { Text(stringResource(R.string.codes_menu_regenerate)) }
            }
        }
    }
}
