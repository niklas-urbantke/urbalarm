package de.urbalarm.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.urbalarm.domain.repository.MorningRepository
import de.urbalarm.domain.stats.MorningSummary
import de.urbalarm.domain.stats.StreakCalculator
import de.urbalarm.domain.time.TimeSource
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    mornings: MorningRepository,
    time: TimeSource,
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = mornings.observeAll().map { records ->
        val streaks = StreakCalculator.compute(records, time.now().zone)
        StatsUiState(
            summary = records.takeIf { it.isNotEmpty() }?.let { MorningSummary.of(it, streaks) },
            recent = records.take(RECENT_COUNT),
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StatsUiState())

    private companion object {
        const val RECENT_COUNT = 30
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
