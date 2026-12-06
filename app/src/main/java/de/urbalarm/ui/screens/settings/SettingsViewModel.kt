package de.urbalarm.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.data.backup.BackupCodec
import de.urbalarm.data.backup.BackupFiles
import de.urbalarm.domain.location.HomeLocation
import de.urbalarm.domain.repository.HomeLocationRepository
import de.urbalarm.domain.usecase.BackupManager
import de.urbalarm.domain.usecase.HomeLocationEditor
import de.urbalarm.location.AddressGeocoder
import de.urbalarm.location.CurrentLocationProvider
import de.urbalarm.setup.Protection
import de.urbalarm.setup.ProtectionCheck
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val protectionCheck: ProtectionCheck,
    private val homeRepository: HomeLocationRepository,
    private val homeEditor: HomeLocationEditor,
    private val locationProvider: CurrentLocationProvider,
    private val geocoder: AddressGeocoder,
    private val backupManager: BackupManager,
    private val backupFiles: BackupFiles,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val eventChannel = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch { homeRepository.observe().collect { home -> _uiState.update { it.copy(home = home) } } }
    }

    // Beim Zurückkehren aus den Android-Einstellungen neu prüfen
    fun refresh() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    protections = protectionCheck.status(),
                    homeLocked = !homeEditor.canChange(),
                    locationAccess = currentAccess(),
                )
            }
        }
    }

    fun setHomeFromCurrentLocation() = locate {
        val fix = locationProvider.currentFix(LOCATE_TIMEOUT_MILLIS) ?: return@locate SettingsEvent.NoLocation
        save(HomeLocation(fix.point))
    }

    fun setHomeFromAddress(address: String) = locate {
        val point = geocoder.lookup(address) ?: return@locate SettingsEvent.AddressNotFound
        save(HomeLocation(point, label = address.trim()))
    }

    fun clearHome() {
        viewModelScope.launch {
            eventChannel.send(if (homeEditor.clear()) SettingsEvent.HomeCleared else SettingsEvent.HomeLocked)
        }
    }

    fun exportBackup(uri: Uri, password: String) {
        viewModelScope.launch {
            val result = runCatching { backupFiles.write(uri, backupManager.collect(), password.toCharArray()) }
            eventChannel.send(if (result.isSuccess) SettingsEvent.BackupSaved else SettingsEvent.BackupFailed)
        }
    }

    fun importBackup(uri: Uri, password: String) {
        viewModelScope.launch {
            val event = try {
                when (backupManager.restore(backupFiles.read(uri, password.toCharArray()))) {
                    BackupManager.RestoreResult.Restored -> SettingsEvent.BackupRestored
                    BackupManager.RestoreResult.Locked -> SettingsEvent.BackupLocked
                }
            } catch (_: BackupCodec.WrongPasswordException) {
                SettingsEvent.BackupWrongPassword
            } catch (_: BackupCodec.InvalidFormatException) {
                SettingsEvent.BackupInvalid
            } catch (_: Exception) {
                SettingsEvent.BackupFailed
            }
            eventChannel.send(event)
        }
    }

    fun setupIntent(protection: Protection): Intent = protectionCheck.setupIntent(protection)

    fun appDetailsIntent(): Intent = protectionCheck.appDetailsIntent()

    private suspend fun save(home: HomeLocation): SettingsEvent =
        if (homeEditor.set(home)) SettingsEvent.HomeSaved else SettingsEvent.HomeLocked

    private fun locate(action: suspend () -> SettingsEvent) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true) }
            val event = action()
            _uiState.update { it.copy(isLocating = false) }
            eventChannel.send(event)
        }
    }

    private fun currentAccess(): LocationAccess = when {
        locationProvider.hasBackgroundPermission -> LocationAccess.Always
        locationProvider.hasPermission -> LocationAccess.WhileInUse
        else -> LocationAccess.None
    }

    private companion object {
        const val LOCATE_TIMEOUT_MILLIS = 20_000L
    }
}
