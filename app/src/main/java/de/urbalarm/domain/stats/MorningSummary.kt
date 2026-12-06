package de.urbalarm.domain.stats

import java.time.Duration

// Kennzahlen für den Statistik-Tab
data class MorningSummary(
    val streaks: StreakCalculator.Streaks,
    val averageDuration: Duration?,
    val totalPenalties: Int,
    val emergencyExits: Int,
) {
    companion object {
        fun of(records: List<MorningRecord>, streaks: StreakCalculator.Streaks): MorningSummary {
            val completed = records.filter { it.outcome == MorningRecord.Outcome.Completed }
            val average = completed.takeIf { it.isNotEmpty() }?.map { it.duration.seconds }?.average()?.let { Duration.ofSeconds(it.toLong()) }
            return MorningSummary(
                streaks = streaks,
                averageDuration = average,
                totalPenalties = records.sumOf { it.penalties },
                emergencyExits = records.count { it.outcome == MorningRecord.Outcome.EmergencyExit },
            )
        }
    }
}
