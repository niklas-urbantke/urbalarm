package de.urbalarm.guard

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.R
import de.urbalarm.ui.ringing.RingingActivity
import javax.inject.Inject

// Bedienungshilfe-Dienst der Sperre Stufe 2. Während eines Alarms hält er Benachrichtigungsleiste,
// Power-Menü und andere Apps fern. In der Sperrfrist verhindert er, dass man urbalarm über die
// Einstellungen beendet, deinstalliert, diesen Dienst abschaltet oder die Uhr verstellt.
@AndroidEntryPoint
class LockdownAccessibilityService : AccessibilityService() {

    @Inject lateinit var guardState: GuardState

    private var lastActionAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED) return
        val packageName = event.packageName?.toString() ?: return

        val context = LockdownPolicy.Context(
            ownPackage = this.packageName,
            isRunActive = guardState.isRunActive.value,
            isLockWindow = guardState.isLockWindow.value,
        )
        if (!context.isRunActive && !context.isLockWindow) return

        val screen = LockdownPolicy.Screen(
            packageName = packageName,
            mentionsOwnApp = context.isLockWindow && LockdownPolicy.isSettingsPackage(packageName) && screenContains(ownAppKeywords()),
            isDateTimeSettings = context.isLockWindow && LockdownPolicy.isSettingsPackage(packageName) && screenContains(dateTimeKeywords()),
        )
        act(LockdownPolicy.decide(context, screen))
    }

    private fun act(action: LockdownPolicy.Action) {
        if (action == LockdownPolicy.Action.None) return
        // Manche Fenster feuern viele Ereignisse hintereinander, nicht jedes Mal reagieren
        val now = SystemClock.elapsedRealtime()
        if (now - lastActionAt < THROTTLE_MS) return
        lastActionAt = now

        when (action) {
            LockdownPolicy.Action.DismissSystemUi -> {
                performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
            LockdownPolicy.Action.BringRingingToFront -> bringRingingToFront()
            LockdownPolicy.Action.LeaveScreen -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
            LockdownPolicy.Action.None -> Unit
        }
    }

    private fun bringRingingToFront() {
        runCatching { startActivity(RingingActivity.intent(this)) }
            .onFailure { Log.w(LOG_TAG, "Klingel-Bildschirm konnte nicht geöffnet werden", it) }
    }

    private fun screenContains(keywords: List<String>): Boolean {
        val root = rootInActiveWindow ?: return false
        return keywords.any { keyword -> root.findAccessibilityNodeInfosByText(keyword).any(::isVisibleText) }
    }

    private fun isVisibleText(node: AccessibilityNodeInfo): Boolean = node.isVisibleToUser

    private fun ownAppKeywords() = listOf(getString(R.string.app_name))

    private fun dateTimeKeywords() = resources.getStringArray(R.array.guard_date_time_titles).toList()

    override fun onInterrupt() = Unit

    private companion object {
        const val THROTTLE_MS = 400L
        const val LOG_TAG = "urbalarm.guard"
    }
}
