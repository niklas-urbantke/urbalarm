package de.urbalarm.data.repository

import de.urbalarm.domain.repository.ActiveRunStore
import de.urbalarm.domain.run.ActiveRun
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

// Hält den laufenden Weckvorgang im Speicher. Ein dauerhafter Speicher, der auch einen
// Neustart übersteht, folgt mit dem Boot-Resume.
class InMemoryActiveRunStore @Inject constructor() : ActiveRunStore {
    private val state = MutableStateFlow<ActiveRun?>(null)
    override val activeRun: StateFlow<ActiveRun?> = state.asStateFlow()

    override suspend fun save(run: ActiveRun) {
        state.value = run
    }

    override suspend fun clear() {
        state.value = null
    }
}
