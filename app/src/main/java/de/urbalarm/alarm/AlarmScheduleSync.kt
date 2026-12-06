package de.urbalarm.alarm

import de.urbalarm.di.ApplicationScope
import de.urbalarm.domain.repository.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import javax.inject.Singleton

// Hält die Einträge im AlarmManager automatisch passend zur Datenbank.
@Singleton
class AlarmScheduleSync @Inject constructor(
    private val alarms: AlarmRepository,
    private val scheduler: AlarmScheduler,
    @ApplicationScope private val scope: CoroutineScope,
) {

    private var known = emptySet<Long>()

    fun start() {
        scope.launch {
            alarms.observeAlarms().collectLatest { list ->
                // Gelöschte Alarme sind nicht mehr in der Liste und müssen extra abgemeldet werden
                val ids = list.map { it.id }.toSet()
                (known - ids).forEach(scheduler::cancel)
                known = ids
                scheduler.sync(list)
            }
        }
    }

    // Für Receiver (Neustart, Zeitänderung, nach dem Klingeln): einmal alles neu eintragen
    suspend fun resyncNow() = withContext(Dispatchers.IO) {
        scheduler.sync(alarms.getAlarms())
    }
}
