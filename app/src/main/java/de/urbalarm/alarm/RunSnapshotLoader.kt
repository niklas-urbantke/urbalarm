package de.urbalarm.alarm

import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.ScheduleMirror
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.run.RunSnapshot
import javax.inject.Inject

// Liefert Orte, Master-Code und Ton für einen neuen Weckvorgang. Ist das Handy seit dem Neustart
// noch nicht entsperrt, kommen die Daten aus dem Spiegel im geräteverschlüsselten Speicher.
class RunSnapshotLoader @Inject constructor(
    private val unlockState: DeviceUnlockState,
    private val stations: StationRepository,
    private val masterCode: MasterCodeRepository,
    private val alarms: AlarmRepository,
    private val mirror: ScheduleMirror,
) {

    suspend fun load(alarmId: Long): RunSnapshot? =
        if (unlockState.isUnlocked) fromDatabase(alarmId) else fromMirror(alarmId)

    private suspend fun fromDatabase(alarmId: Long) = RunSnapshot(
        stations = stations.getStations(),
        masterSecret = masterCode.getMasterCode().secret,
        soundUri = alarms.getAlarm(alarmId)?.soundUri,
    )

    private fun fromMirror(alarmId: Long): RunSnapshot? {
        val content = mirror.read() ?: return null
        val sound = content.triggers.firstOrNull { it.alarmId == alarmId }?.soundUri
        return content.snapshot.copy(soundUri = sound)
    }
}
