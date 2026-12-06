package de.urbalarm.domain.usecase

import de.urbalarm.domain.backup.BackupSnapshot
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.HomeLocationRepository
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.scanner.liveness.CalibrationStore
import kotlinx.coroutines.flow.first
import javax.inject.Inject

// Sammelt alles für ein Backup und spielt eines wieder ein. Das Wiederherstellen ersetzt alle
// Daten und ist deshalb in der Sperrfrist gesperrt, sonst ließen sich so Orte oder Alarme loswerden.
class BackupManager @Inject constructor(
    private val stations: StationRepository,
    private val masterCode: MasterCodeRepository,
    private val alarms: AlarmRepository,
    private val home: HomeLocationRepository,
    private val calibrations: CalibrationStore,
    private val time: TimeSource,
) {

    enum class RestoreResult { Restored, Locked }

    suspend fun collect() = BackupSnapshot(
        stations = stations.getStations(),
        masterSecret = masterCode.getMasterCode().secret,
        alarms = alarms.getAlarms(),
        home = home.get(),
        calibrations = calibrations.observeAll().first(),
    )

    suspend fun restore(snapshot: BackupSnapshot): RestoreResult {
        if (LockWindowPolicy.anyLocked(alarms.getAlarms(), time.now())) return RestoreResult.Locked
        stations.replaceAll(snapshot.stations)
        masterCode.setSecret(snapshot.masterSecret)
        alarms.replaceAll(snapshot.alarms)
        snapshot.home?.let { home.set(it) } ?: home.clear()
        calibrations.replaceAll(snapshot.calibrations)
        return RestoreResult.Restored
    }
}
