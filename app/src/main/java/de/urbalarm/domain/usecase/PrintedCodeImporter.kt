package de.urbalarm.domain.usecase

import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.qr.QrPayload
import de.urbalarm.qr.QrPayloadCodec
import javax.inject.Inject

// Holt bereits gedruckte Codes zurück, etwa nach versehentlichem Löschen. Einen gelöschten Ort
// wieder anlegen geht immer, das macht den Alarm nur schwerer. Einen alten Ausdruck wieder gültig
// machen oder einen Master-Code übernehmen gilt wie Neuerzeugen und ist in der Sperrfrist gesperrt.
class PrintedCodeImporter @Inject constructor(
    private val stations: StationRepository,
    private val masterCode: MasterCodeRepository,
    private val alarms: AlarmRepository,
    private val time: TimeSource,
) {

    sealed interface Candidate {
        data class DeletedStation(val id: String, val secret: String) : Candidate
        data class OutdatedStation(val station: Station, val secret: String) : Candidate
        data class OtherMaster(val secret: String) : Candidate
        data class AlreadyActive(val name: String?) : Candidate
        data object NotUrbalarm : Candidate
    }

    enum class Result { Imported, Locked }

    suspend fun classify(raw: String): Candidate {
        val payload = QrPayloadCodec.decode(raw) ?: return Candidate.NotUrbalarm
        return classify(payload, stations.getStations(), masterCode.getMasterCode())
    }

    suspend fun restoreDeleted(candidate: Candidate.DeletedStation, name: String): Result {
        stations.restoreStation(Station(id = candidate.id, name = name.trim(), secret = candidate.secret, createdAtMillis = time.now().toInstant().toEpochMilli()))
        return Result.Imported
    }

    suspend fun reactivateOutdated(candidate: Candidate.OutdatedStation): Result {
        if (isLocked()) return Result.Locked
        stations.restoreStation(candidate.station.copy(secret = candidate.secret))
        return Result.Imported
    }

    suspend fun adoptMaster(candidate: Candidate.OtherMaster): Result {
        if (isLocked()) return Result.Locked
        masterCode.setSecret(candidate.secret)
        return Result.Imported
    }

    private suspend fun isLocked() = !LockWindowPolicy.canChangeStations(alarms.getAlarms(), time.now())

    companion object {
        fun classify(payload: QrPayload, stations: List<Station>, master: MasterCode): Candidate = when (payload) {
            is QrPayload.MasterCode ->
                if (payload.secret == master.secret) Candidate.AlreadyActive(null) else Candidate.OtherMaster(payload.secret)
            is QrPayload.StationCode -> {
                val station = stations.firstOrNull { it.id == payload.stationId }
                when {
                    station == null -> Candidate.DeletedStation(payload.stationId, payload.secret)
                    station.secret == payload.secret -> Candidate.AlreadyActive(station.name)
                    else -> Candidate.OutdatedStation(station, payload.secret)
                }
            }
        }
    }
}
