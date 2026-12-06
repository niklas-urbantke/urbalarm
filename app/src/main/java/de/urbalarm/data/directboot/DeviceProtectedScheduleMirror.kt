package de.urbalarm.data.directboot

import androidx.core.content.edit
import de.urbalarm.domain.repository.MirrorContent
import de.urbalarm.domain.repository.ScheduleMirror
import javax.inject.Inject

class DeviceProtectedScheduleMirror @Inject constructor(private val store: DeviceProtectedPrefs) : ScheduleMirror {

    override fun read(): MirrorContent? {
        val raw = store.prefs.getString(KEY, null) ?: return null
        return runCatching { RunRecords.fromRecord(RunRecords.json.decodeFromString<MirrorRecord>(raw)) }.getOrNull()
    }

    override fun write(content: MirrorContent) {
        store.prefs.edit { putString(KEY, RunRecords.json.encodeToString(RunRecords.toRecord(content))) }
    }

    private companion object {
        const val KEY = "schedule_mirror"
    }
}
