package de.urbalarm

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import de.urbalarm.alarm.AlarmScheduleSync
import javax.inject.Inject

@HiltAndroidApp
class UrbalarmApp : Application() {

    @Inject lateinit var alarmScheduleSync: AlarmScheduleSync

    override fun onCreate() {
        super.onCreate()
        alarmScheduleSync.start()
    }
}
