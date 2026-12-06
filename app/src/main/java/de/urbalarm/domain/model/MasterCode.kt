package de.urbalarm.domain.model

// Notausgang: beendet jeden laufenden Alarm sofort, zählt aber als Abbruch in der Statistik.
data class MasterCode(val secret: String)
