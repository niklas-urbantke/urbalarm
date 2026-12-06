package de.urbalarm.domain.repository

import de.urbalarm.domain.run.ActiveRun
import kotlinx.coroutines.flow.StateFlow

// Der gerade laufende Weckvorgang, null wenn keiner läuft.
interface ActiveRunStore {
    val activeRun: StateFlow<ActiveRun?>
    suspend fun save(run: ActiveRun)
    suspend fun clear()
}
