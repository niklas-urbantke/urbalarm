package de.urbalarm.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import de.urbalarm.R

// Die vier Tabs der unteren Navigationsleiste.
enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Alarms("alarms", R.string.nav_alarms, Icons.Outlined.Alarm),
    Codes("codes", R.string.nav_codes, Icons.Outlined.QrCode2),
    Stats("stats", R.string.nav_stats, Icons.Outlined.BarChart),
    Settings("settings", R.string.nav_settings, Icons.Outlined.Settings),
}
