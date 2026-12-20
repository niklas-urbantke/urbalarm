package de.urbalarm.ui.screens.settings

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.urbalarm.R

@Composable
fun SettingsScreen(onOpenSetup: () -> Unit, onOpenLicenses: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddressDialog by remember { mutableStateOf(false) }
    // Ablauf Export: Passwort, dann Zieldatei. Import: Datei, dann Passwort.
    var backupDialog by remember { mutableStateOf<BackupDialog?>(null) }
    var exportPassword by remember { mutableStateOf("") }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(BACKUP_MIME)) { uri ->
        uri?.let { viewModel.exportBackup(it, exportPassword) }
        exportPassword = ""
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { backupDialog = BackupDialog.Import(it) }
    }
    val backupFileName = stringResource(R.string.backup_file_name)

    // Erst der Standort im Vordergrund, "Immer erlauben" geht ab Android 11 nur über die Einstellungen
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { viewModel.refresh() }

    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val message = when (event) {
                SettingsEvent.HomeSaved -> R.string.home_saved
                SettingsEvent.HomeCleared -> R.string.home_cleared
                SettingsEvent.NoLocation -> R.string.home_no_location
                SettingsEvent.AddressNotFound -> R.string.home_address_not_found
                SettingsEvent.HomeLocked -> R.string.home_locked
                SettingsEvent.BackupSaved -> R.string.backup_saved
                SettingsEvent.BackupRestored -> R.string.backup_restored
                SettingsEvent.BackupWrongPassword -> R.string.backup_wrong_password
                SettingsEvent.BackupInvalid -> R.string.backup_invalid
                SettingsEvent.BackupLocked -> R.string.backup_locked
                SettingsEvent.BackupFailed -> R.string.backup_failed
            }
            snackbarHostState.showSnackbar(resources.getString(message))
        }
    }

    if (showAddressDialog) {
        AddressDialog(
            onConfirm = { showAddressDialog = false; viewModel.setHomeFromAddress(it) },
            onDismiss = { showAddressDialog = false },
        )
    }

    when (val dialog = backupDialog) {
        null -> Unit
        BackupDialog.Export -> BackupPasswordDialog(
            forExport = true,
            onConfirm = { password ->
                backupDialog = null
                exportPassword = password
                exportLauncher.launch(backupFileName)
            },
            onDismiss = { backupDialog = null },
        )
        is BackupDialog.Import -> BackupPasswordDialog(
            forExport = false,
            onConfirm = { password ->
                backupDialog = null
                viewModel.importBackup(dialog.uri, password)
            },
            onDismiss = { backupDialog = null },
        )
    }

    SettingsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        actions = SettingsActions(
            onSetup = { context.startActivity(viewModel.setupIntent(it)) },
            onOpenAppDetails = { context.startActivity(viewModel.appDetailsIntent()) },
            onUseCurrentLocation = {
                if (state.locationAccess == LocationAccess.None) locationPermission.launch(FOREGROUND_LOCATION) else viewModel.setHomeFromCurrentLocation()
            },
            onEnterAddress = { showAddressDialog = true },
            onClearHome = viewModel::clearHome,
            onOpenSetup = onOpenSetup,
            onOpenLicenses = onOpenLicenses,
            onExportBackup = { backupDialog = BackupDialog.Export },
            onImportBackup = { importLauncher.launch(arrayOf(BACKUP_MIME, ANY_MIME)) },
            onFixLocationPermission = {
                if (state.locationAccess == LocationAccess.None) {
                    locationPermission.launch(FOREGROUND_LOCATION)
                } else {
                    context.startActivity(viewModel.appDetailsIntent())
                }
            },
        ),
    )
}

private sealed interface BackupDialog {
    data object Export : BackupDialog
    data class Import(val uri: Uri) : BackupDialog
}

private const val BACKUP_MIME = "application/json"
private const val ANY_MIME = "*/*"

private val FOREGROUND_LOCATION = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
