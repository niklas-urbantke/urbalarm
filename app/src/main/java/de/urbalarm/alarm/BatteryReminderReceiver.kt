package de.urbalarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.domain.schedule.BatteryReminderPolicy
import javax.inject.Inject

// Abends: Erinnerung ans Laden, wenn der Akku für die Nacht knapp wird.
@AndroidEntryPoint
class BatteryReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var notifications: AlarmNotifications

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_CHECK) return
        // ACTION_BATTERY_CHANGED ist "sticky", der letzte Stand kommt ohne Warten zurück
        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return
        val level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return
        val percent = level * PERCENT / scale
        val status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        if (BatteryReminderPolicy.shouldWarn(percent, charging)) notifications.showBatteryReminder(percent)
    }

    companion object {
        const val ACTION_CHECK = "de.urbalarm.action.BATTERY_CHECK"
        private const val PERCENT = 100
    }
}
