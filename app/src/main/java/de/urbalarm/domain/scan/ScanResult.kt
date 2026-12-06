package de.urbalarm.domain.scan

import de.urbalarm.domain.model.Station

sealed interface ScanResult {
    data class StationMatch(val station: Station) : ScanResult
    data object Master : ScanResult

    // Der Ort existiert, aber das Geheimnis ist alt: ein Ausdruck von vor dem Neuerzeugen
    data class Outdated(val station: Station) : ScanResult

    // urbalarm-Format, aber weder ein bekannter Ort noch der aktuelle Master-Code
    data object Unknown : ScanResult

    // Irgendein anderer QR-Code, zum Beispiel von einer Verpackung
    data object Foreign : ScanResult
}
