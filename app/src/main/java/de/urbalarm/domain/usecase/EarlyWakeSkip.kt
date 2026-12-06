package de.urbalarm.domain.usecase

import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.domain.wake.EarlyWakePolicy
import javax.inject.Inject

// Schaltet den anstehenden Termin ab, nachdem der Nutzer die Wach-Prüfung bestanden hat. Geht
// bewusst an der Sperrfrist vorbei, die Prüfung selbst ist hier der Nachweis.
class EarlyWakeSkip @Inject constructor(
    private val alarms: AlarmRepository,
    private val time: TimeSource,
    private val recorder: MorningRecorder,
) {

    suspend fun skip(alarmId: Long): Boolean {
        val alarm = alarms.getAlarm(alarmId) ?: return false
        val updated = EarlyWakePolicy.skipped(alarm, time.now()) ?: return false
        alarms.save(updated)
        recorder.recordEarlyWake(alarmId, time.now().toInstant())
        return true
    }
}
