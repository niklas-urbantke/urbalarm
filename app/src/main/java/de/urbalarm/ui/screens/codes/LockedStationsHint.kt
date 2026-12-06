package de.urbalarm.ui.screens.codes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.InfoCard
import de.urbalarm.ui.components.InfoTone

@Composable
internal fun LockedStationsHint() {
    InfoCard(icon = Icons.Outlined.Lock, text = stringResource(R.string.codes_locked_hint), tone = InfoTone.Warning)
}
