package de.urbalarm.domain.usecase

import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.time.TimeSource
import javax.inject.Inject

// Orte löschen oder neu erzeugen darf einen Alarm nie leichter machen. Hinzufügen und
// Umbenennen gehen immer.
class StationEditor @Inject constructor(
    private val stations: StationRepository,
    private val alarms: AlarmRepository,
    private val time: TimeSource,
) {

    enum class Result { Done, Locked, WouldLeaveTooFew }

    suspend fun delete(id: String): Result {
        val allAlarms = alarms.getAlarms()
        if (!LockWindowPolicy.canChangeStations(allAlarms, time.now())) return Result.Locked
        // Mit weniger als zwei Orten ließe sich ein aktiver Alarm nicht mehr sinnvoll beenden
        val remaining = stations.getStations().size - 1
        if (allAlarms.any { it.isEnabled } && remaining < AlarmEditor.MIN_STATIONS) return Result.WouldLeaveTooFew
        stations.deleteStation(id)
        return Result.Done
    }

    suspend fun regenerate(id: String): Result {
        if (!LockWindowPolicy.canChangeStations(alarms.getAlarms(), time.now())) return Result.Locked
        stations.regenerateSecret(id)
        return Result.Done
    }
}
