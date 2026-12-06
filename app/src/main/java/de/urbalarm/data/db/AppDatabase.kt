package de.urbalarm.data.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [StationEntity::class, CalibrationEntity::class, AlarmEntity::class, MorningRecordEntity::class],
    version = 6,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4), AutoMigration(from = 4, to = 5), AutoMigration(from = 5, to = 6)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
    abstract fun calibrationDao(): CalibrationDao
    abstract fun alarmDao(): AlarmDao
    abstract fun morningRecordDao(): MorningRecordDao

    companion object {
        const val NAME = "urbalarm.db"
    }
}
