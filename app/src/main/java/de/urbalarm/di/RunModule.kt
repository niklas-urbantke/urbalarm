package de.urbalarm.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.urbalarm.data.directboot.DeviceProtectedActiveRunStore
import de.urbalarm.data.directboot.DeviceProtectedRunPreferences
import de.urbalarm.data.directboot.DeviceProtectedScheduleMirror
import de.urbalarm.domain.repository.ActiveRunStore
import de.urbalarm.domain.repository.RunPreferences
import de.urbalarm.domain.repository.ScheduleMirror
import de.urbalarm.domain.run.AlarmStateMachine
import de.urbalarm.domain.run.RunConfig
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RunModule {

    @Binds
    @Singleton
    abstract fun bindActiveRunStore(impl: DeviceProtectedActiveRunStore): ActiveRunStore

    @Binds
    @Singleton
    abstract fun bindRunPreferences(impl: DeviceProtectedRunPreferences): RunPreferences

    @Binds
    @Singleton
    abstract fun bindScheduleMirror(impl: DeviceProtectedScheduleMirror): ScheduleMirror

    companion object {
        @Provides
        @Singleton
        fun provideStateMachine(): AlarmStateMachine = AlarmStateMachine(RunConfig())
    }
}
