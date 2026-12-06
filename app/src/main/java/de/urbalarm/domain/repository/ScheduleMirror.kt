package de.urbalarm.domain.repository

import de.urbalarm.domain.run.RunSnapshot

// Kopie der nächsten Weckzeiten und Orte im geräteverschlüsselten Speicher. Android löscht beim
// Neustart alle geplanten Alarme, und vor dem ersten Entsperren ist die Datenbank nicht lesbar.
// Mit diesem Spiegel lassen sich Alarme trotzdem sofort nach dem Booten wieder eintragen.
interface ScheduleMirror {
    fun read(): MirrorContent?
    fun write(content: MirrorContent)
}

data class MirroredTrigger(val alarmId: Long, val triggerAtMillis: Long, val soundUri: String?)

data class MirrorContent(val triggers: List<MirroredTrigger>, val snapshot: RunSnapshot)
