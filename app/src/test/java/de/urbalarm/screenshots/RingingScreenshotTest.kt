package de.urbalarm.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.alarm.ScanAttemptResult
import de.urbalarm.ui.ringing.RingingActions
import de.urbalarm.ui.ringing.RingingContent
import de.urbalarm.ui.ringing.RingingStage
import de.urbalarm.ui.ringing.RingingUiState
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
class RingingScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun ringing() = capture(
        "09_ringing",
        RingingUiState(stage = RingingStage.Ringing("Balkon"), scanned = 1, total = 4, feedback = ScanAttemptResult.WrongStation("Balkon")),
    )

    @Test
    fun cooldown() = capture(
        "10_ringing_cooldown",
        RingingUiState(stage = RingingStage.Cooldown("Küche", secondsLeft = 42), scanned = 2, total = 4),
    )

    @Test
    fun wakeCheck() = capture(
        "12_wake_check",
        RingingUiState(stage = RingingStage.WakeCheck("37 + 48", secondsLeft = 94), answerInput = "8"),
    )

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(name: String, state: RingingUiState) {
        composeRule.setContent {
            UrbalarmTheme {
                RingingContent(
                    state = state,
                    actions = RingingActions(),
                    cameraContent = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) },
                )
            }
        }
        captureScreenRoboImage(screenshotPath(name))
    }
}
