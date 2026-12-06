package de.urbalarm.ui.screens.codes

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.qr.QrPayloadCodec
import de.urbalarm.ui.components.ConfirmDialog
import de.urbalarm.ui.components.StationNameDialog

// Zeigt den gerade aktiven Dialog des Codes-Tabs an.
@Composable
internal fun CodesDialogHost(
    dialog: CodesDialog?,
    state: CodesUiState,
    actions: CodesActions,
    onDismiss: () -> Unit,
) {
    when (dialog) {
        null -> Unit

        CodesDialog.AddStation -> {
            val usedNames = state.stations.map { it.name }.toSet()
            StationNameDialog(
                title = stringResource(R.string.codes_add_title),
                initialName = "",
                suggestions = stringArrayResource(R.array.station_suggestions).filterNot { it in usedNames },
                onConfirm = { actions.onAdd(it); onDismiss() },
                onDismiss = onDismiss,
            )
        }

        is CodesDialog.RenameStation -> StationNameDialog(
            title = stringResource(R.string.codes_rename_title),
            initialName = dialog.station.name,
            suggestions = emptyList(),
            onConfirm = { actions.onRename(dialog.station.id, it); onDismiss() },
            onDismiss = onDismiss,
        )

        is CodesDialog.ShowStation -> QrCodeDialog(
            title = dialog.station.name,
            payload = QrPayloadCodec.encode(dialog.station),
            onDismiss = onDismiss,
        )

        is CodesDialog.RegenerateStation -> ConfirmDialog(
            title = stringResource(R.string.codes_regenerate_title, dialog.station.name),
            message = stringResource(R.string.codes_regenerate_message),
            confirmLabel = stringResource(R.string.codes_regenerate_confirm),
            onConfirm = { actions.onRegenerate(dialog.station.id); onDismiss() },
            onDismiss = onDismiss,
        )

        is CodesDialog.DeleteStation -> ConfirmDialog(
            title = stringResource(R.string.codes_delete_title, dialog.station.name),
            message = stringResource(R.string.codes_delete_message),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = { actions.onDelete(dialog.station.id); onDismiss() },
            onDismiss = onDismiss,
        )

        CodesDialog.ShowMaster -> state.masterCode?.let { master ->
            QrCodeDialog(
                title = stringResource(R.string.codes_master_title),
                payload = QrPayloadCodec.encode(master),
                onDismiss = onDismiss,
            )
        }

        CodesDialog.SetMasterText -> MasterTextDialog(
            onConfirm = { actions.onSetMasterText(it); onDismiss() },
            onDismiss = onDismiss,
        )

        CodesDialog.RegenerateMaster -> ConfirmDialog(
            title = stringResource(R.string.codes_master_regenerate_title),
            message = stringResource(R.string.codes_master_regenerate_message),
            confirmLabel = stringResource(R.string.codes_regenerate_confirm),
            onConfirm = { actions.onRegenerateMaster(); onDismiss() },
            onDismiss = onDismiss,
        )
    }
}
