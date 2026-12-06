package de.urbalarm.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.urbalarm.data.prefs.DataStoreHomeLocationRepository
import de.urbalarm.data.prefs.DataStoreMasterCodeRepository
import de.urbalarm.data.prefs.DataStoreSetupPreferences
import de.urbalarm.data.repository.RoomAlarmRepository
import de.urbalarm.data.repository.RoomCalibrationStore
import de.urbalarm.data.repository.RoomMorningRepository
import de.urbalarm.data.time.SystemTimeSource
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.HomeLocationRepository
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.data.repository.RoomStationRepository
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.MorningRepository
import de.urbalarm.domain.repository.SetupPreferences
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.scanner.liveness.CalibrationStore
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStationRepository(impl: RoomStationRepository): StationRepository

    @Binds
    @Singleton
    abstract fun bindMasterCodeRepository(impl: DataStoreMasterCodeRepository): MasterCodeRepository

    @Binds
    @Singleton
    abstract fun bindAlarmRepository(impl: RoomAlarmRepository): AlarmRepository

    @Binds
    @Singleton
    abstract fun bindHomeLocationRepository(impl: DataStoreHomeLocationRepository): HomeLocationRepository

    @Binds
    @Singleton
    abstract fun bindSetupPreferences(impl: DataStoreSetupPreferences): SetupPreferences

    @Binds
    @Singleton
    abstract fun bindMorningRepository(impl: RoomMorningRepository): MorningRepository

    @Binds
    @Singleton
    abstract fun bindTimeSource(impl: SystemTimeSource): TimeSource

    @Binds
    @Singleton
    abstract fun bindCalibrationStore(impl: RoomCalibrationStore): CalibrationStore
}
