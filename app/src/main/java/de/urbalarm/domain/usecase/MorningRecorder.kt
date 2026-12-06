package de.urbalarm.domain.usecase

import de.urbalarm.domain.repository.MorningRepository
import de.urbalarm.domain.run.ActiveRun
import de.urbalarm.domain.stats.MorningRecord
import java.time.Instant
import javax.inject.Inject

// Hält jeden Morgen für die Statistik fest. Probealarme zählen nicht. Vor dem ersten Entsperren
// nach einem Neustart ist die Datenbank nicht erreichbar, dann geht der Eintrag verloren, der
// Alarm selbst funktioniert trotzdem.
class MorningRecorder @Inject constructor(private val mornings: MorningRepository) {

    suspend fun recordRun(run: ActiveRun, finishedAt: Instant) {
        if (run.isTrial) return
        val outcome = if (run.endedByMaster) MorningRecord.Outcome.EmergencyExit else MorningRecord.Outcome.Completed
        save(MorningRecord(alarmId = run.alarmId, startedAt = run.startedAt, finishedAt = finishedAt, outcome = outcome, penalties = run.penaltiesAdded, restarts = run.restarts))
    }

    suspend fun recordEarlyWake(alarmId: Long, at: Instant) = save(MorningRecord(alarmId = alarmId, startedAt = at, finishedAt = at, outcome = MorningRecord.Outcome.EarlyWake))

    suspend fun recordAway(alarmId: Long, at: Instant) = save(MorningRecord(alarmId = alarmId, startedAt = at, finishedAt = at, outcome = MorningRecord.Outcome.Away))

    private suspend fun save(record: MorningRecord) {
        runCatching { mornings.add(record) }
    }
}
