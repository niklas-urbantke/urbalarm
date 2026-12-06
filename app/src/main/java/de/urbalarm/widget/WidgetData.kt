package de.urbalarm.widget

import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.schedule.NextOccurrence
import de.urbalarm.domain.stats.MorningRecord
import de.urbalarm.domain.stats.StreakCalculator
import java.time.ZonedDateTime

// Was das Widget anzeigt, unabhängig von der Darstellung.
data class WidgetData(
    val nextAlarm: ZonedDateTime?,
    val isLocked: Boolean,
    val streak: Int,
) {
    companion object {
        fun of(alarms: List<Alarm>, records: List<MorningRecord>, now: ZonedDateTime): WidgetData {
            val next = NextOccurrence.earliest(alarms, now)
            return WidgetData(
                nextAlarm = next?.second,
                isLocked = LockWindowPolicy.anyLocked(alarms, now),
                streak = StreakCalculator.compute(records, now.zone).current,
            )
        }
    }
}
