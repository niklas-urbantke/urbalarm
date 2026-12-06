package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.ui.screens.codes.CodesActions
import de.urbalarm.ui.screens.codes.CodesContent
import de.urbalarm.ui.screens.codes.CodesDialog
import de.urbalarm.ui.screens.codes.CodesUiState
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
class CodesScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val filledState = CodesUiState(stations = SampleData.stations, masterCode = SampleData.masterCode, isLoading = false)

    @Test
    fun codesList() {
        composeRule.setContent { UrbalarmTheme { CodesContent(state = filledState, actions = CodesActions()) } }
        captureScreen("02_codes_list")
    }

    @Test
    fun codesTooFew() {
        val state = filledState.copy(stations = SampleData.stations.take(1))
        composeRule.setContent { UrbalarmTheme { CodesContent(state = state, actions = CodesActions()) } }
        captureScreen("03_codes_too_few")
    }

    @Test
    fun showStationDialog() {
        composeRule.setContent {
            UrbalarmTheme {
                CodesContent(state = filledState, actions = CodesActions(), initialDialog = CodesDialog.ShowStation(SampleData.stations[2]))
            }
        }
        captureScreen("04_codes_show_qr")
    }

    // Ganzer Bildschirm statt nur Compose-Root, damit Dialoge mit auf dem Bild sind
    @OptIn(ExperimentalRoborazziApi::class)
    private fun captureScreen(name: String) {
        composeRule.mainClock.advanceTimeBy(SETTLE_TIME_MS)
        captureScreenRoboImage(screenshotPath(name))
    }

    private companion object {
        const val SETTLE_TIME_MS = 1_000L
    }
}
