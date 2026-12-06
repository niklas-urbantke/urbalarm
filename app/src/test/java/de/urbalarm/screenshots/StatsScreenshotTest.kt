package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.domain.stats.MorningRecord
import de.urbalarm.domain.stats.MorningRecord.Outcome
import de.urbalarm.domain.stats.MorningSummary
import de.urbalarm.domain.stats.StreakCalculator
import de.urbalarm.ui.screens.stats.StatsContent
import de.urbalarm.ui.screens.stats.StatsUiState
import de.urbalarm.ui.theme.UrbalarmTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [SCREENSHOT_SDK], qualifiers = SCREENSHOT_QUALIFIERS)
class StatsScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val berlin = ZoneId.of("Europe/Berlin")

    private fun morning(day: Int, outcome: Outcome, seconds: Long, penalties: Int = 0): MorningRecord {
        val start = ZonedDateTime.of(2026, 12, day, 6, 30, 0, 0, berlin).toInstant()
        return MorningRecord(id = day.toLong(), alarmId = 1, startedAt = start, finishedAt = start.plus(Duration.ofSeconds(seconds)), outcome = outcome, penalties = penalties)
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun stats() {
        val records = listOf(
            morning(11, Outcome.Completed, 252),
            morning(10, Outcome.Completed, 318, penalties = 1),
            morning(9, Outcome.EarlyWake, 0),
            morning(8, Outcome.Completed, 287),
            morning(7, Outcome.EmergencyExit, 95),
            morning(5, Outcome.Away, 0),
        )
        val state = StatsUiState(summary = MorningSummary.of(records, StreakCalculator.compute(records, berlin)), recent = records, isLoading = false)
        composeRule.setContent { UrbalarmTheme { StatsContent(state) } }
        captureScreenRoboImage(screenshotPath("16_stats"))
    }
}
