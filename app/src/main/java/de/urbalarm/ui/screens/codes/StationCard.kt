package de.urbalarm.ui.screens.codes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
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
import de.urbalarm.ui.theme.UrbalarmTheme

@Composable
internal fun StationCard(
    station: Station,
    canChange: Boolean,
    onShow: () -> Unit,
    onRename: () -> Unit,
    onRegenerate: () -> Unit,
    onDelete: () -> Unit,
    onToggleNeverFirst: () -> Unit,
    onPrint: () -> Unit,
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
            Column(modifier = Modifier.weight(1f)) {
                Text(text = station.name, style = MaterialTheme.typography.titleLarge)
                if (station.neverFirst) {
                    Text(
                        text = stringResource(R.string.codes_never_first_badge),
                        style = MaterialTheme.typography.bodyMedium,
                        color = UrbalarmTheme.extendedColors.mutedContent,
                    )
                }
            }
            StationMenu(
                canChange = canChange,
                neverFirst = station.neverFirst,
                onShow = onShow,
                onRename = onRename,
                onRegenerate = onRegenerate,
                onDelete = onDelete,
                onToggleNeverFirst = onToggleNeverFirst,
                onPrint = onPrint,
            )
        }
    }
}

@Composable
private fun StationMenu(
    canChange: Boolean,
    neverFirst: Boolean,
    onShow: () -> Unit,
    onRename: () -> Unit,
    onRegenerate: () -> Unit,
    onDelete: () -> Unit,
    onToggleNeverFirst: () -> Unit,
    onPrint: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.action_more))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            MenuEntry(R.string.codes_menu_show, Icons.Outlined.QrCode2) { expanded = false; onShow() }
            MenuEntry(R.string.codes_menu_print, Icons.Outlined.Print) { expanded = false; onPrint() }
            MenuEntry(R.string.codes_menu_rename, Icons.Outlined.Edit) { expanded = false; onRename() }
            MenuEntry(
                labelRes = if (neverFirst) R.string.codes_menu_allow_first else R.string.codes_menu_never_first,
                icon = if (neverFirst) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
            ) { expanded = false; onToggleNeverFirst() }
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
