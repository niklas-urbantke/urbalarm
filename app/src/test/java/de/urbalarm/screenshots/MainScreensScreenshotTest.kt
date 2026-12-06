package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import de.urbalarm.ui.navigation.AppNavHost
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

    @Test
    fun alarmListEmpty() {
        composeRule.setContent { UrbalarmTheme { AppNavHost() } }
        composeRule.onRoot().captureRoboImage(screenshotPath("01_alarms_empty"))
    }
}
