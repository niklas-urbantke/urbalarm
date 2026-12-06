package de.urbalarm.data.directboot

import android.util.Log
import androidx.core.content.edit
import de.urbalarm.domain.repository.ActiveRunStore
import de.urbalarm.domain.run.ActiveRun
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

// Laufender Weckvorgang im geräteverschlüsselten Speicher. Übersteht Abstürze und Neustarts.
@Singleton
class DeviceProtectedActiveRunStore @Inject constructor(private val store: DeviceProtectedPrefs) : ActiveRunStore {

    private val state = MutableStateFlow(load())
    override val activeRun: StateFlow<ActiveRun?> = state.asStateFlow()

    override suspend fun save(run: ActiveRun) {
        state.value = run
        // commit statt apply: Der Stand muss auf der Platte sein, bevor jemand den Strom zieht
        store.prefs.edit(commit = true) { putString(KEY, RunRecords.json.encodeToString(RunRecords.toRecord(run))) }
    }

    override suspend fun clear() {
        state.value = null
        store.prefs.edit(commit = true) { remove(KEY) }
    }

    private fun load(): ActiveRun? {
        val raw = store.prefs.getString(KEY, null) ?: return null
        return runCatching { RunRecords.fromRecord(RunRecords.json.decodeFromString<ActiveRunRecord>(raw)) }
            .onFailure { Log.w(LOG_TAG, "Gespeicherter Weckvorgang ist unlesbar und wird verworfen", it) }
            .getOrNull()
    }

    private companion object {
        const val KEY = "active_run"
        const val LOG_TAG = "urbalarm.run"
    }
}
