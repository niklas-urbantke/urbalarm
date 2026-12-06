package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.setup.SetupItem
import de.urbalarm.ui.screens.setup.SetupActions
import de.urbalarm.ui.screens.setup.SetupContent
import de.urbalarm.ui.screens.setup.SetupUiState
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
class SetupScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun setupHalfDone() {
        val done = setOf(SetupItem.Notifications, SetupItem.Camera, SetupItem.FullScreen, SetupItem.Overlay, SetupItem.Stations)
        val state = SetupUiState(SetupItem.entries.associateWith { it in done })
        composeRule.setContent { UrbalarmTheme { SetupContent(state = state, actions = SetupActions()) } }
        captureScreenRoboImage(screenshotPath("15_setup"))
    }
}
