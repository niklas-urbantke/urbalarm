package de.urbalarm.scanner

import de.urbalarm.scanner.liveness.LivenessSample

// Schnittstelle zwischen Kamera-Engine und Logik (ViewModel). Wird vom Analyse-Thread aufgerufen.
interface ScannerListener {

    // Entscheidet, ob für diesen Code die Bildschirm-Prüfung mit der Lampe laufen soll.
    fun onCodeDetected(raw: String): ProbeDecision

    // sample ist null, wenn das Gerät keine Taschenlampe hat oder die Messung abgebrochen wurde.
    fun onProbeFinished(raw: String, sample: LivenessSample?)

    // Während der Messung soll man das Handy ruhig halten
    fun onProbeStarted(raw: String) = Unit
}

enum class ProbeDecision { Probe, Ignore }
