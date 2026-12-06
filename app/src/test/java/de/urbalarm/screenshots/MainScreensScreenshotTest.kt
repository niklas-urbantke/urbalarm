package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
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

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [SCREENSHOT_SDK], qualifiers = SCREENSHOT_QUALIFIERS)
class MainScreensScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun alarmListEmpty() {
        composeRule.setContent {
            UrbalarmTheme { AlarmListContent(state = AlarmListUiState(isLoading = false), actions = AlarmListActions()) }
        }
        captureScreenRoboImage(screenshotPath("01_alarms_empty"))
    }
}
