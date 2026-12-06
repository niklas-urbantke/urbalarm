package de.urbalarm.data.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [StationEntity::class, CalibrationEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
    abstract fun calibrationDao(): CalibrationDao

    companion object {
        const val NAME = "urbalarm.db"
    }
}
