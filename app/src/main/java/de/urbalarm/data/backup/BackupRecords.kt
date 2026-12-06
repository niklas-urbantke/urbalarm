package de.urbalarm.data.backup

import de.urbalarm.domain.backup.BackupSnapshot
import de.urbalarm.domain.location.GeoPoint
import de.urbalarm.domain.location.HomeLocation
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.model.Station
import de.urbalarm.scanner.liveness.LivenessMeasurement
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.DayOfWeek
import java.time.LocalTime

// Klartext-Format eines Backups, bevor es verschlüsselt wird.

@Serializable
internal data class BackupStation(val id: String, val name: String, val secret: String, val createdAt: Long, val neverFirst: Boolean)

@Serializable
internal data class BackupAlarm(
    val time: String,
    val days: List<Int>,
    val enabled: Boolean,
    val lockWindowHours: Int,
    val soundUri: String?,
    val label: String,
)

@Serializable
internal data class BackupHome(val latitude: Double, val longitude: Double, val label: String, val radiusMeters: Double)

@Serializable
internal data class BackupCalibration(val lightGain: Double, val darkGain: Double, val texture: Double)

@Serializable
internal data class BackupData(
    val stations: List<BackupStation>,
    val masterSecret: String,
    val alarms: List<BackupAlarm>,
    val home: BackupHome?,
    val calibrations: Map<String, BackupCalibration>,
)

object BackupRecords {

    private val json = Json { ignoreUnknownKeys = true }

    fun encode(snapshot: BackupSnapshot): ByteArray = json.encodeToString(
        BackupData(
            stations = snapshot.stations.map { BackupStation(it.id, it.name, it.secret, it.createdAtMillis, it.neverFirst) },
            masterSecret = snapshot.masterSecret,
            // Ohne id: beim Wiederherstellen vergibt die Datenbank neue
            alarms = snapshot.alarms.map { BackupAlarm(it.time.toString(), it.days.map(DayOfWeek::getValue), it.isEnabled, it.lockWindowHours, it.soundUri, it.label) },
            home = snapshot.home?.let { BackupHome(it.point.latitude, it.point.longitude, it.label, it.radiusMeters) },
            calibrations = snapshot.calibrations.mapValues { (_, m) -> BackupCalibration(m.lightGain, m.darkGain, m.texture) },
        ),
    ).toByteArray()

    fun decode(bytes: ByteArray): BackupSnapshot {
        val data = json.decodeFromString<BackupData>(bytes.decodeToString())
        return BackupSnapshot(
            stations = data.stations.map { Station(it.id, it.name, it.secret, it.createdAt, it.neverFirst) },
            masterSecret = data.masterSecret,
            alarms = data.alarms.map {
                Alarm(
                    time = LocalTime.parse(it.time),
                    days = it.days.map(DayOfWeek::of).toSet(),
                    isEnabled = it.enabled,
                    lockWindowHours = it.lockWindowHours,
                    soundUri = it.soundUri,
                    label = it.label,
                )
            },
            home = data.home?.let { HomeLocation(GeoPoint(it.latitude, it.longitude), it.label, it.radiusMeters) },
            calibrations = data.calibrations.mapValues { (_, c) -> LivenessMeasurement(c.lightGain, c.darkGain, c.texture) },
        )
    }
}
