package de.urbalarm

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import de.urbalarm.alarm.AlarmScheduleSync
import de.urbalarm.alarm.DeviceUnlockState
import de.urbalarm.alarm.RingingController
import de.urbalarm.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class UrbalarmApp : Application() {

    @Inject lateinit var alarmScheduleSync: AlarmScheduleSync
    @Inject lateinit var ringingController: RingingController
    @Inject lateinit var unlockState: DeviceUnlockState
    @Inject @ApplicationScope lateinit var scope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        // Vor dem ersten Entsperren nach einem Neustart ist die Datenbank nicht lesbar, dann
        // übernimmt der BootReceiver den Abgleich, sobald das Handy entsperrt ist
        if (unlockState.isUnlocked) alarmScheduleSync.start()
        // Wurde der Prozess mitten im Weckvorgang beendet, laufen Timer und Schrittzähler weiter
        scope.launch { ringingController.resumeIfActive(startService = false) }
    }
}
