package de.urbalarm.ui.screens.codes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.SnackbarHostState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.urbalarm.R
import de.urbalarm.ui.screens.scanner.ScannerMode

// Verbindet den Codes-Tab mit dem ViewModel. Die eigentliche Oberfläche steckt in CodesContent.
@Composable
fun CodesScreen(onOpenScanner: (ScannerMode) -> Unit, viewModel: CodesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(PDF_MIME_TYPE)) { uri ->
        uri?.let(viewModel::exportPdf)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val message = when (event) {
                CodesEvent.ExportSucceeded -> R.string.codes_export_success
                CodesEvent.ExportFailed -> R.string.codes_export_failed
                CodesEvent.BlockedByLock -> R.string.codes_blocked_lock
                CodesEvent.BlockedTooFew -> R.string.codes_blocked_too_few
                CodesEvent.MasterTextSaved -> R.string.codes_master_text_saved
            }
            snackbarHostState.showSnackbar(resources.getString(message))
        }
    }

    val exportFileName = stringResource(R.string.codes_export_file_name)
    CodesContent(
        state = state,
        snackbarHostState = snackbarHostState,
        actions = CodesActions(
            onAdd = viewModel::addStation,
            onRename = viewModel::renameStation,
            onRegenerate = viewModel::regenerateStation,
            onDelete = viewModel::deleteStation,
            onRegenerateMaster = viewModel::regenerateMaster,
            onSetMasterText = viewModel::setMasterText,
            onToggleNeverFirst = viewModel::setNeverFirst,
            onExport = { exportLauncher.launch(exportFileName) },
            onTestScanner = { onOpenScanner(ScannerMode.Test) },
            onCalibrate = { onOpenScanner(ScannerMode.Calibrate) },
            onImportPrinted = { onOpenScanner(ScannerMode.Import) },
        ),
    )
}

private const val PDF_MIME_TYPE = "application/pdf"
