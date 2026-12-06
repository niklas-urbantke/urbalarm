package de.urbalarm.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import de.urbalarm.domain.model.Alarm
import java.time.DayOfWeek
import java.time.LocalTime

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val hour: Int,
    val minute: Int,
    // Bit 0 = Montag ... Bit 6 = Sonntag
    @ColumnInfo(name = "days_mask") val daysMask: Int,
    val enabled: Boolean,
    @ColumnInfo(name = "lock_window_hours") val lockWindowHours: Int,
    @ColumnInfo(name = "sound_uri") val soundUri: String?,
    val label: String,
    @ColumnInfo(name = "skipped_occurrence") val skippedOccurrenceMillis: Long? = null,
)

fun AlarmEntity.toDomain() = Alarm(
    id = id,
    time = LocalTime.of(hour, minute),
    days = DayOfWeek.entries.filter { daysMask and (1 shl it.ordinal) != 0 }.toSet(),
    isEnabled = enabled,
    lockWindowHours = lockWindowHours,
    soundUri = soundUri,
    label = label,
    skippedOccurrenceMillis = skippedOccurrenceMillis,
)

fun Alarm.toEntity() = AlarmEntity(
    id = id,
    hour = time.hour,
    minute = time.minute,
    daysMask = days.fold(0) { mask, day -> mask or (1 shl day.ordinal) },
    enabled = isEnabled,
    lockWindowHours = lockWindowHours,
    soundUri = soundUri,
    label = label,
    skippedOccurrenceMillis = skippedOccurrenceMillis,
)
