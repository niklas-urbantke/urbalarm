package de.urbalarm.ui.screens.scanner

// Test: zeigt nur an, was erkannt wurde, mit Messwerten.
// Calibrate: speichert die Messwerte der echten Ausdrucke als Referenz.
// Import: holt bereits gedruckte Codes zurück, z. B. nach versehentlichem Löschen.
enum class ScannerMode { Test, Calibrate, Import }
