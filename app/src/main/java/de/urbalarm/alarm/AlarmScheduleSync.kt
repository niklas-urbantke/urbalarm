package de.urbalarm.alarm

import de.urbalarm.di.ApplicationScope
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.MirrorContent
import de.urbalarm.domain.repository.MirroredTrigger
import de.urbalarm.domain.repository.ScheduleMirror
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.run.RunSnapshot
import de.urbalarm.domain.schedule.BatteryReminderPolicy
import de.urbalarm.domain.schedule.NextOccurrence
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

// Hält die Einträge im AlarmManager automatisch passend zur Datenbank und schreibt bei jeder
// Änderung den Spiegel für den Neustart.
@Singleton
class AlarmScheduleSync @Inject constructor(
    private val alarms: AlarmRepository,
    private val stations: StationRepository,
    private val masterCode: MasterCodeRepository,
    private val scheduler: AlarmScheduler,
    private val mirror: ScheduleMirror,
    private val time: TimeSource,
    private val widgetUpdater: WidgetUpdater,
    @ApplicationScope private val scope: CoroutineScope,
) {

    private val started = AtomicBoolean(false)
    private var known = emptySet<Long>()

    // Erst aufrufen, wenn das Handy entsperrt ist, vorher ist die Datenbank nicht lesbar
    fun start() {
        if (!started.compareAndSet(false, true)) return
        scope.launch {
            combine(alarms.observeAlarms(), stations.observeStations(), masterCode.observeMasterCode()) { a, s, m -> Triple(a, s, m) }
                .collectLatest { (alarmList, stationList, master) ->
                    // Gelöschte Alarme sind nicht mehr in der Liste und müssen extra abgemeldet werden
                    val ids = alarmList.map { it.id }.toSet()
                    (known - ids).forEach(scheduler::cancel)
                    known = ids
                    scheduler.sync(alarmList)
                    scheduler.scheduleBatteryReminder(BatteryReminderPolicy.reminderTime(alarmList, time.now())?.toInstant()?.toEpochMilli())
                    writeMirror(alarmList, stationList, master)
                    widgetUpdater.update()
                }
        }
    }

    // Für Receiver (Neustart, Zeitänderung, nach dem Klingeln): einmal alles neu eintragen
    suspend fun resyncNow() = withContext(Dispatchers.IO) {
        scheduler.sync(alarms.getAlarms())
    }

    private fun writeMirror(alarmList: List<Alarm>, stationList: List<Station>, master: MasterCode) {
        val now = time.now()
        val triggers = alarmList.mapNotNull { alarm ->
            NextOccurrence.of(alarm, now)?.let { MirroredTrigger(alarm.id, it.toInstant().toEpochMilli(), alarm.soundUri) }
        }
        mirror.write(MirrorContent(triggers, RunSnapshot(stations = stationList, masterSecret = master.secret)))
    }
}
