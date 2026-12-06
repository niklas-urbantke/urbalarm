package de.urbalarm.guard

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.ui.ringing.RingingActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

// Holt den Klingel-Bildschirm zurück, sobald man ihn verlässt: per Home, über eine andere
// Benachrichtigung, über die App-Übersicht oder durch Ausschalten des Displays.
@Singleton
class RelaunchGuard @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tracker: RingingScreenTracker,
    private val overlay: OverlayAnchor,
) {

    private var job: Job? = null

    fun start(scope: CoroutineScope) {
        if (job?.isActive == true) return
        job = scope.launch(Dispatchers.Main) {
            overlay.show()
            while (isActive) {
                if (!tracker.isInForeground) relaunch()
                delay(CHECK_INTERVAL_MS)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        overlay.hide()
    }

    private fun relaunch() {
        runCatching { context.startActivity(RingingActivity.intent(context)) }
            .onFailure { Log.w(LOG_TAG, "Klingel-Bildschirm konnte nicht zurückgeholt werden", it) }
    }

    private companion object {
        const val CHECK_INTERVAL_MS = 1_000L
        const val LOG_TAG = "urbalarm.guard"
    }
}
