package de.urbalarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

// Uhrzeit oder Zeitzone wurden geändert: Alarme neu eintragen. Laufende Wächter in der
// Sperrfrist bleiben dabei bewusst stehen (siehe AlarmScheduler).
@AndroidEntryPoint
class TimeChangeReceiver : BroadcastReceiver() {

    @Inject lateinit var scheduleSync: AlarmScheduleSync
    @Inject lateinit var unlockState: DeviceUnlockState
    @Inject @ApplicationScope lateinit var scope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_TIME_CHANGED && intent.action != Intent.ACTION_TIMEZONE_CHANGED) return
        if (!unlockState.isUnlocked) return
        val pending = goAsync()
        scope.launch {
            try {
                scheduleSync.resyncNow()
            } finally {
                pending.finish()
            }
        }
    }
}
