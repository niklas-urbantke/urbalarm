package de.urbalarm.ui.screens.codes

import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.model.Station as StationModel

data class CodesUiState(
    val stations: List<Station> = emptyList(),
    val masterCode: MasterCode? = null,
    val isLoading: Boolean = true,
    // Ein Alarm ist in seiner Sperrfrist: Orte löschen und neu erzeugen geht dann nicht
    val isLocked: Boolean = false,
) {
    // Mit nur einem Ort gäbe es keine Reihenfolge und keinen Strafcode
    val hasEnoughStations: Boolean get() = stations.size >= MIN_STATIONS
    val canExport: Boolean get() = stations.isNotEmpty() && masterCode != null

    companion object {
        const val MIN_STATIONS = 2
    }
}

// Was gedruckt werden soll: alle Codes, ein einzelner Ort oder der Master-Code
sealed interface PrintTarget {
    data object All : PrintTarget
    data class Station(val station: StationModel) : PrintTarget
    data object Master : PrintTarget
}

// Einmalige Rückmeldungen an die Oberfläche
enum class CodesEvent { ExportSucceeded, ExportFailed, BlockedByLock, BlockedTooFew, MasterTextSaved }

// Welcher Dialog gerade offen ist. Ein einziges Feld statt vieler Booleans.
sealed interface CodesDialog {
    data object AddStation : CodesDialog
    data class RenameStation(val station: Station) : CodesDialog
    data class ShowStation(val station: Station) : CodesDialog
    data class RegenerateStation(val station: Station) : CodesDialog
    data class DeleteStation(val station: Station) : CodesDialog
    data object ShowMaster : CodesDialog
    data object RegenerateMaster : CodesDialog
    data object SetMasterText : CodesDialog
}
