package de.urbalarm.setup

import android.content.Intent

// Punkte des Einrichtungsassistenten in der angezeigten Reihenfolge.
enum class SetupItem(val isOptional: Boolean = false) {
    Notifications,
    Camera,
    ActivityRecognition,
    FullScreen,
    Overlay,
    BatteryOptimization,
    Stations,
    Calibration(isOptional = true),
    Accessibility(isOptional = true),
    DeviceAdmin(isOptional = true),
}

// Was ein Knopf im Assistenten tut
sealed interface SetupAction {
    data class RequestPermission(val permission: String) : SetupAction
    data class OpenSystemScreen(val intent: Intent) : SetupAction
    data object OpenCodes : SetupAction
    data object OpenCalibration : SetupAction
}
