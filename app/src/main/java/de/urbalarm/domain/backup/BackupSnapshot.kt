package de.urbalarm.domain.backup

import de.urbalarm.domain.location.HomeLocation
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.model.Station
import de.urbalarm.scanner.liveness.LivenessMeasurement

// Alles, was ein Backup enthält. Mit den Geheimnissen der Orte funktionieren die aufgehängten
// Ausdrucke auch auf einem neuen Handy weiter.
data class BackupSnapshot(
    val stations: List<Station>,
    val masterSecret: String,
    val alarms: List<Alarm>,
    val home: HomeLocation?,
    val calibrations: Map<String, LivenessMeasurement>,
)
