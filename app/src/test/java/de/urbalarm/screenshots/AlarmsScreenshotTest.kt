package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.domain.model.Alarm
import de.urbalarm.ui.screens.alarmeditor.AlarmEditorActions
import de.urbalarm.ui.screens.alarmeditor.AlarmEditorContent
import de.urbalarm.ui.screens.alarmeditor.AlarmEditorUiState
import de.urbalarm.ui.screens.alarms.AlarmItem
import de.urbalarm.ui.screens.alarms.AlarmListActions
import de.urbalarm.ui.screens.alarms.AlarmListContent
import de.urbalarm.ui.screens.alarms.AlarmListUiState
import de.urbalarm.ui.theme.UrbalarmTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalTime

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [SCREENSHOT_SDK], qualifiers = SCREENSHOT_QUALIFIERS)
class AlarmsScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val workdays = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
    private val weekdayAlarm = Alarm(id = 1, time = LocalTime.of(6, 30), days = workdays)

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun alarmList() {
        val state = AlarmListUiState(
            items = listOf(
                AlarmItem(weekdayAlarm, untilNext = Duration.ofHours(7).plusMinutes(12), isLocked = true),
                AlarmItem(Alarm(id = 2, time = LocalTime.of(9, 0), days = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)), Duration.ofDays(5), false),
                AlarmItem(Alarm(id = 3, time = LocalTime.of(14, 15), isEnabled = false), null, false),
            ),
            isLoading = false,
        )
        composeRule.setContent { UrbalarmTheme { AlarmListContent(state = state, actions = AlarmListActions()) } }
        captureScreenRoboImage(screenshotPath("07_alarm_list"))
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun alarmEditorLocked() {
        val state = AlarmEditorUiState(draft = weekdayAlarm, isLoading = false, isLocked = true, soundTitle = "Morgenröte")
        composeRule.setContent { UrbalarmTheme { AlarmEditorContent(state = state, actions = AlarmEditorActions()) } }
        captureScreenRoboImage(screenshotPath("08_alarm_editor_locked"))
    }
}
