package de.urbalarm.ui.navigation

import de.urbalarm.ui.screens.alarmeditor.AlarmEditorViewModel
import de.urbalarm.ui.screens.earlywake.EarlyWakeViewModel
import de.urbalarm.ui.screens.scanner.ScannerMode
import de.urbalarm.ui.screens.scanner.ScannerViewModel

// Routen außerhalb der unteren Tabs.
object AppRoutes {
    const val SETUP = "setup"
    const val LICENSES = "licenses"

    const val SCANNER_PATTERN = "scanner/{${ScannerViewModel.ARG_MODE}}"

    fun scanner(mode: ScannerMode) = "scanner/${mode.name}"

    const val ALARM_EDITOR_PATTERN = "alarm/{${AlarmEditorViewModel.ARG_ALARM_ID}}"

    fun alarmEditor(alarmId: Long) = "alarm/$alarmId"

    const val EARLY_WAKE_PATTERN = "earlywake/{${EarlyWakeViewModel.ARG_ALARM_ID}}"

    fun earlyWake(alarmId: Long) = "earlywake/$alarmId"
}
