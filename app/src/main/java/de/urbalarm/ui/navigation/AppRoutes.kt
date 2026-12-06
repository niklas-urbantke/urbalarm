package de.urbalarm.ui.navigation

import de.urbalarm.ui.screens.alarmeditor.AlarmEditorViewModel
import de.urbalarm.ui.screens.scanner.ScannerMode
import de.urbalarm.ui.screens.scanner.ScannerViewModel

// Routen außerhalb der unteren Tabs.
object AppRoutes {
    const val SCANNER_PATTERN = "scanner/{${ScannerViewModel.ARG_MODE}}"

    fun scanner(mode: ScannerMode) = "scanner/${mode.name}"

    const val ALARM_EDITOR_PATTERN = "alarm/{${AlarmEditorViewModel.ARG_ALARM_ID}}"

    fun alarmEditor(alarmId: Long) = "alarm/$alarmId"
}
