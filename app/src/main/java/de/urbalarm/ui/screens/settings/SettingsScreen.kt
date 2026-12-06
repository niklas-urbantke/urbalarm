package de.urbalarm.ui.screens.settings

import android.Manifest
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.urbalarm.R

@Composable
fun SettingsScreen(onOpenSetup: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddressDialog by remember { mutableStateOf(false) }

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

private val FOREGROUND_LOCATION = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
