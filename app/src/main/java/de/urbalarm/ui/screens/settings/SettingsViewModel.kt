package de.urbalarm.ui.screens.settings

import android.content.Intent
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.setup.Protection
import de.urbalarm.setup.ProtectionCheck
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(private val protectionCheck: ProtectionCheck) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    // Beim Zurückkehren aus den Android-Einstellungen neu prüfen
    fun refresh() {
        _uiState.value = SettingsUiState(protections = protectionCheck.status())
    }

    fun setupIntent(protection: Protection): Intent = protectionCheck.setupIntent(protection)

    fun appDetailsIntent(): Intent = protectionCheck.appDetailsIntent()
}
