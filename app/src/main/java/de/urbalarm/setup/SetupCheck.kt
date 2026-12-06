package de.urbalarm.setup

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.usecase.AlarmEditor
import de.urbalarm.scanner.liveness.CalibrationStore
import kotlinx.coroutines.flow.first
import javax.inject.Inject

// Prüft alle Punkte des Einrichtungsassistenten und liefert die passende Aktion zum Erledigen.
class SetupCheck @Inject constructor(
    @ApplicationContext private val context: Context,
    private val protectionCheck: ProtectionCheck,
    private val stations: StationRepository,
    private val calibrations: CalibrationStore,
) {

    suspend fun status(): Map<SetupItem, Boolean> {
        val protections = protectionCheck.status()
        val stationList = stations.getStations()
        val calibrated = calibrations.observeAll().first().keys
        return mapOf(
            SetupItem.Notifications to granted(Manifest.permission.POST_NOTIFICATIONS),
            SetupItem.Camera to granted(Manifest.permission.CAMERA),
            SetupItem.ActivityRecognition to granted(Manifest.permission.ACTIVITY_RECOGNITION),
            SetupItem.FullScreen to protections.getValue(Protection.FullScreen),
            SetupItem.Overlay to protections.getValue(Protection.Overlay),
            SetupItem.BatteryOptimization to isIgnoringBatteryOptimizations(),
            SetupItem.Stations to (stationList.size >= AlarmEditor.MIN_STATIONS),
            SetupItem.Calibration to (stationList.isNotEmpty() && stationList.all { it.id in calibrated }),
            SetupItem.Accessibility to protections.getValue(Protection.Accessibility),
            SetupItem.DeviceAdmin to protections.getValue(Protection.DeviceAdmin),
        )
    }

    // Wecker sind ein zulässiger Grund für die Akku-Ausnahme, und urbalarm kommt nicht über den Play Store
    @SuppressLint("BatteryLife")
    fun action(item: SetupItem): SetupAction = when (item) {
        SetupItem.Notifications -> SetupAction.RequestPermission(Manifest.permission.POST_NOTIFICATIONS)
        SetupItem.Camera -> SetupAction.RequestPermission(Manifest.permission.CAMERA)
        SetupItem.ActivityRecognition -> SetupAction.RequestPermission(Manifest.permission.ACTIVITY_RECOGNITION)
        SetupItem.FullScreen -> SetupAction.OpenSystemScreen(protectionCheck.setupIntent(Protection.FullScreen))
        SetupItem.Overlay -> SetupAction.OpenSystemScreen(protectionCheck.setupIntent(Protection.Overlay))
        SetupItem.BatteryOptimization -> SetupAction.OpenSystemScreen(
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.fromParts("package", context.packageName, null)),
        )
        SetupItem.Stations -> SetupAction.OpenCodes
        SetupItem.Calibration -> SetupAction.OpenCalibration
        SetupItem.Accessibility -> SetupAction.OpenSystemScreen(protectionCheck.setupIntent(Protection.Accessibility))
        SetupItem.DeviceAdmin -> SetupAction.OpenSystemScreen(protectionCheck.setupIntent(Protection.DeviceAdmin))
    }

    private fun isIgnoringBatteryOptimizations(): Boolean =
        context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)

    private fun granted(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
