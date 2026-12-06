package de.urbalarm.ui.screens.scanner

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.domain.usecase.PrintedCodeImporter.Candidate
import de.urbalarm.ui.components.ConfirmDialog
import de.urbalarm.ui.components.StationNameDialog

data class ImportActions(
    val onNameConfirmed: (String) -> Unit = {},
    val onConfirm: () -> Unit = {},
    val onDismiss: () -> Unit = {},
)

// Rückfragen beim Einscannen eines bereits gedruckten Codes.
@Composable
internal fun ImportDialogs(candidate: Candidate?, actions: ImportActions) {
    when (candidate) {
        is Candidate.DeletedStation -> StationNameDialog(
            title = stringResource(R.string.import_deleted_title),
            initialName = "",
            suggestions = emptyList(),
            onConfirm = actions.onNameConfirmed,
            onDismiss = actions.onDismiss,
        )
        is Candidate.OutdatedStation -> ConfirmDialog(
            title = stringResource(R.string.import_outdated_title, candidate.station.name),
            message = stringResource(R.string.import_outdated_message, candidate.station.name),
            confirmLabel = stringResource(R.string.import_confirm),
            onConfirm = actions.onConfirm,
            onDismiss = actions.onDismiss,
        )
        is Candidate.OtherMaster -> ConfirmDialog(
            title = stringResource(R.string.import_master_title),
            message = stringResource(R.string.import_master_message),
            confirmLabel = stringResource(R.string.import_confirm),
            onConfirm = actions.onConfirm,
            onDismiss = actions.onDismiss,
        )
        else -> Unit
    }
}
