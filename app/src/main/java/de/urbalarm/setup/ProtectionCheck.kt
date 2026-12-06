package de.urbalarm.setup

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.R
import de.urbalarm.alarm.AlarmNotifications
import de.urbalarm.guard.LockdownAccessibilityService
import de.urbalarm.guard.OverlayAnchor
import de.urbalarm.guard.UninstallAdminReceiver
import javax.inject.Inject

// Welche Schutzfunktionen gerade aktiv sind und wie man sie einschaltet.
enum class Protection { FullScreen, Overlay, Accessibility, DeviceAdmin }

class ProtectionCheck @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notifications: AlarmNotifications,
    private val overlay: OverlayAnchor,
) {

    private val adminComponent = ComponentName(context, UninstallAdminReceiver::class.java)

    fun status(): Map<Protection, Boolean> = mapOf(
        Protection.FullScreen to notifications.canUseFullScreen(),
        Protection.Overlay to overlay.isPermitted,
        Protection.Accessibility to isAccessibilityEnabled(),
        Protection.DeviceAdmin to context.getSystemService(DevicePolicyManager::class.java).isAdminActive(adminComponent),
    )

    fun setupIntent(protection: Protection): Intent = when (protection) {
        Protection.FullScreen -> SystemSettings.fullScreenIntentSettings(context)
        Protection.Overlay -> SystemSettings.overlaySettings(context)
        Protection.Accessibility -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        Protection.DeviceAdmin -> Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, context.getString(R.string.admin_explanation))
    }

    // Für "Eingeschränkte Einstellungen zulassen", das Android bei APK-Installationen verlangt
    fun appDetailsIntent(): Intent = SystemSettings.appDetails(context)

    private fun isAccessibilityEnabled(): Boolean {
        val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        val component = ComponentName(context, LockdownAccessibilityService::class.java)
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == component }
    }
}
