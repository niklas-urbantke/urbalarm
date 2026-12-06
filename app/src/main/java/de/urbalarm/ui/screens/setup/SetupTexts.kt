package de.urbalarm.ui.screens.setup

import de.urbalarm.R
import de.urbalarm.setup.SetupItem

internal fun SetupItem.titleRes(): Int = when (this) {
    SetupItem.Notifications -> R.string.setup_notifications_title
    SetupItem.Camera -> R.string.setup_camera_title
    SetupItem.ActivityRecognition -> R.string.setup_activity_title
    SetupItem.FullScreen -> R.string.protection_fullscreen_title
    SetupItem.Overlay -> R.string.protection_overlay_title
    SetupItem.BatteryOptimization -> R.string.setup_battery_title
    SetupItem.Stations -> R.string.setup_stations_title
    SetupItem.Calibration -> R.string.setup_calibration_title
    SetupItem.Accessibility -> R.string.protection_accessibility_title
    SetupItem.DeviceAdmin -> R.string.protection_admin_title
}

internal fun SetupItem.descriptionRes(): Int = when (this) {
    SetupItem.Notifications -> R.string.setup_notifications_description
    SetupItem.Camera -> R.string.setup_camera_description
    SetupItem.ActivityRecognition -> R.string.setup_activity_description
    SetupItem.FullScreen -> R.string.protection_fullscreen_description
    SetupItem.Overlay -> R.string.protection_overlay_description
    SetupItem.BatteryOptimization -> R.string.setup_battery_description
    SetupItem.Stations -> R.string.setup_stations_description
    SetupItem.Calibration -> R.string.setup_calibration_description
    SetupItem.Accessibility -> R.string.protection_accessibility_description
    SetupItem.DeviceAdmin -> R.string.protection_admin_description
}

internal fun SetupItem.actionRes(): Int = when (this) {
    SetupItem.Notifications, SetupItem.Camera, SetupItem.ActivityRecognition -> R.string.setup_action_allow
    SetupItem.Stations -> R.string.setup_action_codes
    SetupItem.Calibration -> R.string.setup_action_calibrate
    else -> R.string.protection_setup
}
