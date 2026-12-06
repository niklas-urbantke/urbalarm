package de.urbalarm.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.domain.repository.SetupPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

// App-weiter Zustand für die Navigation, zurzeit nur: Wurde die Einrichtung schon abgeschlossen?
@HiltViewModel
class AppViewModel @Inject constructor(setupPreferences: SetupPreferences) : ViewModel() {
    // null, solange der gespeicherte Wert noch nicht gelesen ist
    val setupCompleted: StateFlow<Boolean?> = setupPreferences.observeCompleted()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
