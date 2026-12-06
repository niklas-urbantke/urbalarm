package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.domain.wake.MathTask
import de.urbalarm.ui.screens.earlywake.EarlyWakeActions
import de.urbalarm.ui.screens.earlywake.EarlyWakeContent
import de.urbalarm.ui.screens.earlywake.EarlyWakeUiState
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
class EarlyWakeScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    // Nur der erste Schritt, die Textschritte enthalten Eingabefelder, die Robolectric nicht rendert
    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun mathStep() {
        val state = EarlyWakeUiState(task = MathTask(9, 14, MathTask.Operator.Times), answerInput = "12")
        composeRule.setContent { UrbalarmTheme { EarlyWakeContent(state = state, actions = EarlyWakeActions()) } }
        captureScreenRoboImage(screenshotPath("13_early_wake"))
    }
}
