package de.urbalarm.ui.screens.codes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.domain.model.Station
import de.urbalarm.qr.QrPayloadCodec
import de.urbalarm.ui.components.QrImage
import de.urbalarm.ui.theme.Dimens

@Composable
internal fun StationCard(
    station: Station,
    canChange: Boolean,
    onShow: () -> Unit,
    onRename: () -> Unit,
    onRegenerate: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        onClick = onShow,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
        Row(
            modifier = Modifier.padding(Dimens.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceM),
        ) {
            QrImage(
                payload = QrPayloadCodec.encode(station),
                contentDescription = null,
                modifier = Modifier.size(Dimens.qrThumbnailSize),
            )
            Text(
                text = station.name,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            StationMenu(canChange = canChange, onShow = onShow, onRename = onRename, onRegenerate = onRegenerate, onDelete = onDelete)
        }
    }
}

@Composable
private fun StationMenu(
    canChange: Boolean,
    onShow: () -> Unit,
    onRename: () -> Unit,
    onRegenerate: () -> Unit,
    onDelete: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.action_more))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            MenuEntry(R.string.codes_menu_show, Icons.Outlined.QrCode2) { expanded = false; onShow() }
            MenuEntry(R.string.codes_menu_rename, Icons.Outlined.Edit) { expanded = false; onRename() }
            MenuEntry(R.string.codes_menu_regenerate, Icons.Outlined.Refresh, enabled = canChange) { expanded = false; onRegenerate() }
            MenuEntry(R.string.action_delete, Icons.Outlined.Delete, enabled = canChange) { expanded = false; onDelete() }
        }
    }
}

@Composable
private fun MenuEntry(labelRes: Int, icon: ImageVector, enabled: Boolean = true, onClick: () -> Unit) {
    DropdownMenuItem(
        enabled = enabled,
        text = { Text(stringResource(labelRes)) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        onClick = onClick,
    )
}
