package de.urbalarm.ui.screens.codes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.theme.Dimens

// Alle Callbacks des Codes-Tabs gebündelt, damit CodesContent ohne ViewModel testbar bleibt.
data class CodesActions(
    val onAdd: (name: String) -> Unit = {},
    val onRename: (id: String, name: String) -> Unit = { _, _ -> },
    val onRegenerate: (id: String) -> Unit = {},
    val onDelete: (id: String) -> Unit = {},
    val onRegenerateMaster: () -> Unit = {},
    val onSetMasterText: (String) -> Unit = {},
    val onToggleNeverFirst: (id: String, neverFirst: Boolean) -> Unit = { _, _ -> },
    val onExport: (PrintTarget) -> Unit = {},
    val onTestScanner: () -> Unit = {},
    val onCalibrate: () -> Unit = {},
    val onImportPrinted: () -> Unit = {},
)

@Composable
fun CodesContent(
    state: CodesUiState,
    actions: CodesActions,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    initialDialog: CodesDialog? = null,
) {
    var dialog by remember { mutableStateOf(initialDialog) }

    AppScreenScaffold(
        title = stringResource(R.string.nav_codes),
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = actions.onImportPrinted) {
                Icon(Icons.Outlined.DocumentScanner, contentDescription = stringResource(R.string.import_title))
            }
            IconButton(onClick = actions.onTestScanner, enabled = state.stations.isNotEmpty()) {
                Icon(Icons.Outlined.QrCodeScanner, contentDescription = stringResource(R.string.codes_test_scanner))
            }
            IconButton(onClick = actions.onCalibrate, enabled = state.stations.isNotEmpty()) {
                Icon(Icons.Outlined.Tune, contentDescription = stringResource(R.string.codes_calibrate))
            }
            IconButton(onClick = { actions.onExport(PrintTarget.All) }, enabled = state.canExport) {
                Icon(Icons.Outlined.Print, contentDescription = stringResource(R.string.codes_export))
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { dialog = CodesDialog.AddStation },
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.codes_add)) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = Dimens.screenPadding,
                end = Dimens.screenPadding,
                top = Dimens.spaceS,
                bottom = Dimens.fabClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.listItemSpacing),
        ) {
            if (!state.isLoading && !state.hasEnoughStations) {
                item { MinimumStationsHint(stationCount = state.stations.size) }
            }
            if (state.isLocked) {
                item { LockedStationsHint() }
            }
            if (state.stations.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.codes_section_stations, state.stations.size),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
            items(state.stations, key = { it.id }) { station ->
                StationCard(
                    station = station,
                    canChange = !state.isLocked,
                    onShow = { dialog = CodesDialog.ShowStation(station) },
                    onRename = { dialog = CodesDialog.RenameStation(station) },
                    onRegenerate = { dialog = CodesDialog.RegenerateStation(station) },
                    onDelete = { dialog = CodesDialog.DeleteStation(station) },
                    onToggleNeverFirst = { actions.onToggleNeverFirst(station.id, !station.neverFirst) },
                    onPrint = { actions.onExport(PrintTarget.Station(station)) },
                )
            }
            state.masterCode?.let {
                item {
                    MasterCodeCard(
                        onShow = { dialog = CodesDialog.ShowMaster },
                        onRegenerate = { dialog = CodesDialog.RegenerateMaster },
                        onSetText = { dialog = CodesDialog.SetMasterText },
                        onPrint = { actions.onExport(PrintTarget.Master) },
                    )
                }
            }
        }
    }

    CodesDialogHost(
        dialog = dialog,
        state = state,
        actions = actions,
        onDismiss = { dialog = null },
    )
}
