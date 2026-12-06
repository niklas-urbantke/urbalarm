package de.urbalarm.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.urbalarm.data.prefs.DataStoreRunPreferences
import de.urbalarm.data.repository.InMemoryActiveRunStore
import de.urbalarm.domain.repository.ActiveRunStore
import de.urbalarm.domain.repository.RunPreferences
import de.urbalarm.domain.run.AlarmStateMachine
import de.urbalarm.domain.run.RunConfig
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RunModule {

    @Binds
    @Singleton
    abstract fun bindActiveRunStore(impl: InMemoryActiveRunStore): ActiveRunStore

    @Binds
    @Singleton
    abstract fun bindRunPreferences(impl: DataStoreRunPreferences): RunPreferences

    companion object {
        @Provides
        @Singleton
        fun provideStateMachine(): AlarmStateMachine = AlarmStateMachine(RunConfig())
    }
}
