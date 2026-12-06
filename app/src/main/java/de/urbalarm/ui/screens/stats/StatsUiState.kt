package de.urbalarm.ui.screens.stats

import de.urbalarm.domain.stats.MorningRecord
import de.urbalarm.domain.stats.MorningSummary

data class StatsUiState(
    val summary: MorningSummary? = null,
    val recent: List<MorningRecord> = emptyList(),
    val isLoading: Boolean = true,
)
