package de.urbalarm.data.directboot

import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.MirrorContent
import de.urbalarm.domain.repository.MirroredTrigger
import de.urbalarm.domain.run.ActiveRun
import de.urbalarm.domain.run.RunPhase
import de.urbalarm.domain.run.RunSnapshot
import de.urbalarm.domain.wake.MathTask
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant

// Speicherformat für den geräteverschlüsselten Speicher. Bewusst getrennt vom Domänenmodell,
// damit dieses frei von Serialisierungsdetails bleibt.

@Serializable
internal data class StationRecord(val id: String, val name: String, val secret: String, val neverFirst: Boolean)

@Serializable
internal data class SnapshotRecord(val stations: List<StationRecord>, val masterSecret: String?, val soundUri: String?)

@Serializable
internal data class MathTaskRecord(val left: Int, val right: Int, val operator: String)

@Serializable
internal data class ActiveRunRecord(
    val alarmId: Long,
    val startedAtMillis: Long,
    val route: List<String>,
    val position: Int,
    val phase: String,
    val phaseAtMillis: Long?,
    val wakeTask: MathTaskRecord? = null,
    val penaltiesAdded: Int,
    val stepsAtLastScan: Long?,
    val endedByMaster: Boolean,
    val isTrial: Boolean,
    val neverFirst: Set<String>,
    val snapshot: SnapshotRecord,
    val restarts: Int = 0,
)

@Serializable
internal data class TriggerRecord(val alarmId: Long, val triggerAtMillis: Long, val soundUri: String?)

@Serializable
internal data class MirrorRecord(val triggers: List<TriggerRecord>, val snapshot: SnapshotRecord)

internal object RunRecords {

    val json = Json { ignoreUnknownKeys = true }

    private const val PHASE_RINGING = "ringing"
    private const val PHASE_COOLDOWN = "cooldown"
    private const val PHASE_FINISHED = "finished"
    private const val PHASE_WAKE_PENDING = "wake_pending"
    private const val PHASE_WAKE_CHECK = "wake_check"

    fun toRecord(run: ActiveRun) = ActiveRunRecord(
        alarmId = run.alarmId,
        startedAtMillis = run.startedAt.toEpochMilli(),
        route = run.route,
        position = run.position,
        phase = when (run.phase) {
            RunPhase.Ringing -> PHASE_RINGING
            is RunPhase.Cooldown -> PHASE_COOLDOWN
            is RunPhase.WakeCheckPending -> PHASE_WAKE_PENDING
            is RunPhase.WakeCheck -> PHASE_WAKE_CHECK
            is RunPhase.Finished -> PHASE_FINISHED
        },
        phaseAtMillis = when (val phase = run.phase) {
            RunPhase.Ringing -> null
            is RunPhase.Cooldown -> phase.endsAt.toEpochMilli()
            is RunPhase.WakeCheckPending -> phase.at.toEpochMilli()
            is RunPhase.WakeCheck -> phase.deadline.toEpochMilli()
            is RunPhase.Finished -> phase.at.toEpochMilli()
        },
        wakeTask = (run.phase as? RunPhase.WakeCheck)?.task?.let { MathTaskRecord(it.left, it.right, it.operator.name) },
        penaltiesAdded = run.penaltiesAdded,
        stepsAtLastScan = run.stepsAtLastScan,
        endedByMaster = run.endedByMaster,
        isTrial = run.isTrial,
        neverFirst = run.neverFirst,
        snapshot = toRecord(run.snapshot),
        restarts = run.restarts,
    )

    fun fromRecord(record: ActiveRunRecord) = ActiveRun(
        alarmId = record.alarmId,
        startedAt = Instant.ofEpochMilli(record.startedAtMillis),
        route = record.route,
        position = record.position,
        phase = when (record.phase) {
            PHASE_COOLDOWN -> RunPhase.Cooldown(Instant.ofEpochMilli(record.phaseAtMillis ?: 0))
            PHASE_FINISHED -> RunPhase.Finished(Instant.ofEpochMilli(record.phaseAtMillis ?: 0))
            PHASE_WAKE_PENDING -> RunPhase.WakeCheckPending(Instant.ofEpochMilli(record.phaseAtMillis ?: 0))
            PHASE_WAKE_CHECK -> RunPhase.WakeCheck(
                deadline = Instant.ofEpochMilli(record.phaseAtMillis ?: 0),
                task = record.wakeTask?.let { MathTask(it.left, it.right, MathTask.Operator.valueOf(it.operator)) }
                    ?: MathTask(0, 0, MathTask.Operator.Plus),
            )
            else -> RunPhase.Ringing
        },
        penaltiesAdded = record.penaltiesAdded,
        stepsAtLastScan = record.stepsAtLastScan,
        endedByMaster = record.endedByMaster,
        isTrial = record.isTrial,
        neverFirst = record.neverFirst,
        snapshot = fromRecord(record.snapshot),
        restarts = record.restarts,
    )

    fun toRecord(snapshot: RunSnapshot) = SnapshotRecord(
        stations = snapshot.stations.map { StationRecord(it.id, it.name, it.secret, it.neverFirst) },
        masterSecret = snapshot.masterSecret,
        soundUri = snapshot.soundUri,
    )

    fun fromRecord(record: SnapshotRecord) = RunSnapshot(
        stations = record.stations.map { Station(id = it.id, name = it.name, secret = it.secret, createdAtMillis = 0, neverFirst = it.neverFirst) },
        masterSecret = record.masterSecret,
        soundUri = record.soundUri,
    )

    fun toRecord(content: MirrorContent) = MirrorRecord(
        triggers = content.triggers.map { TriggerRecord(it.alarmId, it.triggerAtMillis, it.soundUri) },
        snapshot = toRecord(content.snapshot),
    )

    fun fromRecord(record: MirrorRecord) = MirrorContent(
        triggers = record.triggers.map { MirroredTrigger(it.alarmId, it.triggerAtMillis, it.soundUri) },
        snapshot = fromRecord(record.snapshot),
    )
}
