package de.urbalarm.ui.screens.codes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import de.urbalarm.R
import de.urbalarm.ui.components.InfoCard

@Composable
internal fun MinimumStationsHint(stationCount: Int) {
    val missing = CodesUiState.MIN_STATIONS - stationCount
    InfoCard(icon = Icons.Outlined.Info, text = pluralStringResource(R.plurals.codes_minimum_hint, missing, missing))
}
