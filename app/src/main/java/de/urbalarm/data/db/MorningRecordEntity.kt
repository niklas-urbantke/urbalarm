package de.urbalarm.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import de.urbalarm.domain.stats.MorningRecord
import java.time.Instant

@Entity(tableName = "morning_records")
data class MorningRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "alarm_id") val alarmId: Long,
    @ColumnInfo(name = "started_at") val startedAtMillis: Long,
    @ColumnInfo(name = "finished_at") val finishedAtMillis: Long,
    val outcome: String,
    val penalties: Int,
    val restarts: Int,
)

fun MorningRecordEntity.toDomain() = MorningRecord(
    id = id,
    alarmId = alarmId,
    startedAt = Instant.ofEpochMilli(startedAtMillis),
    finishedAt = Instant.ofEpochMilli(finishedAtMillis),
    // Unbekannte Werte aus späteren Versionen zählen als geschafft statt abzustürzen
    outcome = MorningRecord.Outcome.entries.firstOrNull { it.name == outcome } ?: MorningRecord.Outcome.Completed,
    penalties = penalties,
    restarts = restarts,
)

fun MorningRecord.toEntity() = MorningRecordEntity(
    id = id,
    alarmId = alarmId,
    startedAtMillis = startedAt.toEpochMilli(),
    finishedAtMillis = finishedAt.toEpochMilli(),
    outcome = outcome.name,
    penalties = penalties,
    restarts = restarts,
)
