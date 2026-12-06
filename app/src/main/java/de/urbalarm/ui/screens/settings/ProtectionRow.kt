package de.urbalarm.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.setup.Protection
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

@Composable
internal fun ProtectionRow(protection: Protection, isActive: Boolean, onSetup: () -> Unit) {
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
                imageVector = if (isActive) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = if (isActive) UrbalarmTheme.extendedColors.success else MaterialTheme.colorScheme.error,
            )
            // Knopf unter dem Text, damit lange deutsche Wörter nicht mitten drin umbrechen
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
                Text(stringResource(protection.titleRes()), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(protection.descriptionRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = UrbalarmTheme.extendedColors.mutedContent,
                )
                if (!isActive) {
                    OutlinedButton(onClick = onSetup) { Text(stringResource(R.string.protection_setup)) }
                }
            }
        }
    }
}

private fun Protection.titleRes(): Int = when (this) {
    Protection.FullScreen -> R.string.protection_fullscreen_title
    Protection.Overlay -> R.string.protection_overlay_title
    Protection.Accessibility -> R.string.protection_accessibility_title
    Protection.DeviceAdmin -> R.string.protection_admin_title
}

private fun Protection.descriptionRes(): Int = when (this) {
    Protection.FullScreen -> R.string.protection_fullscreen_description
    Protection.Overlay -> R.string.protection_overlay_description
    Protection.Accessibility -> R.string.protection_accessibility_description
    Protection.DeviceAdmin -> R.string.protection_admin_description
}
