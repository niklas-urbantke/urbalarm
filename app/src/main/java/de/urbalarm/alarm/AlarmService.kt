package de.urbalarm.alarm

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.R
import de.urbalarm.di.ApplicationScope
import de.urbalarm.domain.run.ActiveRun
import de.urbalarm.domain.run.RunPhase
import de.urbalarm.guard.RelaunchGuard
import de.urbalarm.guard.VolumeGuard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// Läuft im Vordergrund, solange ein Weckvorgang aktiv ist. Spielt den Ton beim Klingeln, schweigt
// im Cooldown und beendet sich, wenn der Vorgang vorbei ist.
@AndroidEntryPoint
class AlarmService : Service() {

    @Inject lateinit var controller: RingingController
    @Inject lateinit var audio: AudioController
    @Inject lateinit var vibration: VibrationController
    @Inject lateinit var notifications: AlarmNotifications
    @Inject lateinit var relaunchGuard: RelaunchGuard
    @Inject lateinit var volumeGuard: VolumeGuard
    @Inject @ApplicationScope lateinit var scope: CoroutineScope

    private var observeJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        notifications.ensureChannel()
        val notification = notifications.ringing(getString(R.string.notification_ringing_text))
        // Den Diensttyp gibt es erst ab Android 14, auf Android 13 ist keiner nötig
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(AlarmNotifications.NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED)
        } else {
            startForeground(AlarmNotifications.NOTIFICATION_ID, notification)
        }
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG)
            .apply { acquire(MAX_WAKE_LOCK_MS) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (observeJob == null) {
            observeJob = scope.launch {
                // Nach einem Absturz startet Android den Dienst neu, dann den Vorgang fortsetzen
                controller.resumeIfActive(startService = false)
                observeRun()
            }
        }
        return START_STICKY
    }

    private suspend fun observeRun() {
        controller.activeRun
            .distinctUntilChanged { old, new -> old?.phase == new?.phase && old?.position == new?.position && old?.route == new?.route }
            .collect { run -> react(run) }
    }

    private fun react(run: ActiveRun?) {
        when (val phase = run?.phase) {
            RunPhase.Ringing -> {
                relaunchGuard.start(scope)
                audio.start(run.snapshot.soundUri)
                vibration.start()
                volumeGuard.start()
                notifications.update(targetText(run))
            }
            is RunPhase.Cooldown -> {
                relaunchGuard.start(scope)
                silence()
                notifications.update(targetText(run))
            }
            // Wartezeit vor dem Wach-Check: das Handy ist frei benutzbar
            is RunPhase.WakeCheckPending -> {
                relaunchGuard.stop()
                silence()
                notifications.update(getString(R.string.notification_wake_check_pending, formatClock(phase.at)))
            }
            // Wach-Check: Vollbild und Vibration, aber kein Ton
            is RunPhase.WakeCheck -> {
                relaunchGuard.start(scope)
                volumeGuard.stop()
                audio.stop()
                vibration.start()
                notifications.update(getString(R.string.notification_wake_check))
            }
            is RunPhase.Finished, null -> stopRinging()
        }
    }

    private fun silence() {
        volumeGuard.stop()
        audio.stop()
        vibration.stop()
    }

    private fun formatClock(at: Instant): String = at.atZone(ZoneId.systemDefault()).toLocalTime().format(CLOCK_FORMAT)

    private fun targetText(run: ActiveRun): String {
        val name = run.snapshot.stationName(run.currentTarget) ?: return getString(R.string.notification_ringing_text)
        return getString(R.string.notification_next_station, name)
    }

    private fun stopRinging() {
        relaunchGuard.stop()
        volumeGuard.stop()
        audio.stop()
        vibration.stop()
        observeJob?.cancel()
        observeJob = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        relaunchGuard.stop()
        volumeGuard.stop()
        audio.stop()
        vibration.stop()
        observeJob?.cancel()
        wakeLock?.takeIf { it.isHeld }?.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private companion object {
        const val WAKE_LOCK_TAG = "urbalarm:ringing"
        val CLOCK_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        // Sicherheitsgrenze, falls etwas hängen bleibt
        const val MAX_WAKE_LOCK_MS = 60 * 60 * 1000L
    }
}
