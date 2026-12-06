package de.urbalarm.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.MainActivity
import de.urbalarm.R
import de.urbalarm.ui.ringing.RingingActivity
import javax.inject.Inject

// Benachrichtigung während des Klingelns. Sie öffnet den Klingel-Bildschirm als Vollbild, auch
// über dem Sperrbildschirm. Der Ton selbst kommt vom AudioController, nicht vom Kanal.
class AlarmNotifications @Inject constructor(@ApplicationContext private val context: Context) {

    private val manager = context.getSystemService(NotificationManager::class.java)

    fun ensureChannel() {
        val channel = NotificationChannel(CHANNEL_RINGING, context.getString(R.string.notification_channel_ringing), NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, context.getString(R.string.notification_channel_reminders), NotificationManager.IMPORTANCE_DEFAULT),
        )
    }

    fun showBatteryReminder(percent: Int) {
        ensureChannel()
        val openApp = PendingIntent.getActivity(
            context,
            REQUEST_REMINDER,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.battery_reminder_title))
            .setContentText(context.getString(R.string.battery_reminder_text, percent))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        // Ohne Erlaubnis für Benachrichtigungen bleibt die Erinnerung einfach aus
        runCatching { manager.notify(BATTERY_NOTIFICATION_ID, notification) }
    }

    // Erst ab Android 14 kann der Nutzer die Vollbild-Erlaubnis entziehen, davor gilt sie immer
    fun canUseFullScreen(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE || manager.canUseFullScreenIntent()

    fun ringing(text: String): Notification {
        val openRinging = PendingIntent.getActivity(
            context,
            REQUEST_RINGING,
            RingingActivity.intent(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(context, CHANNEL_RINGING)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_ringing_title))
            .setContentText(text)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(openRinging)
            .setFullScreenIntent(openRinging, true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    fun update(text: String) = manager.notify(NOTIFICATION_ID, ringing(text))

    companion object {
        const val NOTIFICATION_ID = 1001
        private const val CHANNEL_RINGING = "ringing"
        private const val CHANNEL_REMINDERS = "reminders"
        private const val REQUEST_RINGING = 1
        private const val REQUEST_REMINDER = 2
        private const val BATTERY_NOTIFICATION_ID = 1002
    }
}
