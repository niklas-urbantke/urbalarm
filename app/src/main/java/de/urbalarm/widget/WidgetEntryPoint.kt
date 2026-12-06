package de.urbalarm.widget

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.MorningRepository
import de.urbalarm.domain.time.TimeSource

// Glance-Widgets unterstützen keine Hilt-Injektion, deshalb der Zugriff über einen EntryPoint.
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun alarms(): AlarmRepository
    fun mornings(): MorningRepository
    fun time(): TimeSource
}
