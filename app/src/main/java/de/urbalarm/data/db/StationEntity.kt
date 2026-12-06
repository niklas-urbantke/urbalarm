package de.urbalarm.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import de.urbalarm.domain.model.Station

@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val secret: String,
    @ColumnInfo(name = "created_at") val createdAtMillis: Long,
    @ColumnInfo(name = "never_first", defaultValue = "0") val neverFirst: Boolean = false,
)

fun Station.toEntity() =
    StationEntity(id = id, name = name, secret = secret, createdAtMillis = createdAtMillis, neverFirst = neverFirst)

fun StationEntity.toDomain() =
    Station(id = id, name = name, secret = secret, createdAtMillis = createdAtMillis, neverFirst = neverFirst)
