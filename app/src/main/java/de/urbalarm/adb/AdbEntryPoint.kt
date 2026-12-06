package de.urbalarm.adb

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// ContentProvider werden vor der Application erzeugt und unterstützen kein @AndroidEntryPoint,
// deshalb der Zugriff über einen Hilt-EntryPoint.
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AdbEntryPoint {
    fun commandHandler(): AdbCommandHandler
}
