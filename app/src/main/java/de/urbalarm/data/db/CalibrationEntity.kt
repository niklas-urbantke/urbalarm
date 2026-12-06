package de.urbalarm.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import de.urbalarm.scanner.liveness.LivenessMeasurement

@Entity(tableName = "liveness_calibrations")
data class CalibrationEntity(
    @PrimaryKey @ColumnInfo(name = "code_key") val codeKey: String,
    @ColumnInfo(name = "light_gain") val lightGain: Double,
    @ColumnInfo(name = "dark_gain") val darkGain: Double,
    val texture: Double,
    @ColumnInfo(name = "measured_at") val measuredAtMillis: Long,
)

fun CalibrationEntity.toMeasurement() = LivenessMeasurement(lightGain = lightGain, darkGain = darkGain, texture = texture)
