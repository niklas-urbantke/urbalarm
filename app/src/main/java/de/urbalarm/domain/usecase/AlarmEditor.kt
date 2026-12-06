package de.urbalarm.domain.usecase

import de.urbalarm.domain.lock.EditDecision
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.time.TimeSource
import javax.inject.Inject

// Alle Änderungen an Alarmen aus der Oberfläche laufen hier durch und beachten die Sperrfrist.
class AlarmEditor @Inject constructor(
    private val alarms: AlarmRepository,
    private val stations: StationRepository,
    private val time: TimeSource,
) {

    sealed interface Result {
        data class Saved(val id: Long) : Result
        data object Deleted : Result
        data class Rejected(val reason: EditDecision.Reason) : Result
        data object NotEnoughStations : Result
        data object NotFound : Result
    }

    suspend fun save(alarm: Alarm): Result {
        if (alarm.isEnabled && !hasEnoughStations()) return Result.NotEnoughStations
        if (!alarm.isNew) {
            val old = alarms.getAlarm(alarm.id) ?: return Result.NotFound
            val decision = LockWindowPolicy.validateEdit(old, alarm, time.now())
            if (decision is EditDecision.Rejected) return Result.Rejected(decision.reason)
        }
        return Result.Saved(alarms.save(alarm))
    }

    suspend fun setEnabled(id: Long, enabled: Boolean): Result {
        val alarm = alarms.getAlarm(id) ?: return Result.NotFound
        return save(alarm.copy(isEnabled = enabled))
    }

    suspend fun delete(id: Long): Result {
        val alarm = alarms.getAlarm(id) ?: return Result.NotFound
        if (!LockWindowPolicy.canDelete(alarm, time.now())) return Result.Rejected(EditDecision.Reason.Disabled)
        alarms.delete(id)
        return Result.Deleted
    }

    private suspend fun hasEnoughStations() = stations.getStations().size >= MIN_STATIONS

    companion object {
        const val MIN_STATIONS = 2
    }
}
