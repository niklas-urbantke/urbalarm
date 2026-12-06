package de.urbalarm.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.scanner.liveness.LivenessMeasurement
import de.urbalarm.ui.screens.scanner.CalibrationRow
import de.urbalarm.ui.screens.scanner.ScanFeedback
import de.urbalarm.ui.screens.scanner.ScanPhase
import de.urbalarm.ui.screens.scanner.ScanTarget
import de.urbalarm.ui.screens.scanner.ScannerContent
import de.urbalarm.ui.screens.scanner.ScannerMode
import de.urbalarm.ui.screens.scanner.ScannerUiState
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
class ScannerScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val bad = ScanTarget.Station(key = "station-2", name = "Bad")

    @Test
    fun screenRejected() {
        val measurement = LivenessMeasurement(lightGain = 31.0, darkGain = 29.0, texture = 0.04)
        capture("05_scanner_screen_rejected", ScannerUiState(ScannerMode.Test, ScanPhase.Feedback(ScanFeedback.ScreenRejected(bad, measurement))))
    }

    @Test
    fun calibration() {
        val rows = SampleData.stations.mapIndexed { i, s -> CalibrationRow(ScanTarget.Station(s.id, s.name), isCalibrated = i < 3) } +
            CalibrationRow(ScanTarget.Master, isCalibrated = false)
        val measurement = LivenessMeasurement(lightGain = 84.0, darkGain = 9.0, texture = 0.012)
        capture(
            "06_scanner_calibration",
            ScannerUiState(ScannerMode.Calibrate, ScanPhase.Feedback(ScanFeedback.Calibrated(bad, measurement)), rows),
        )
    }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(name: String, state: ScannerUiState) {
        composeRule.setContent {
            UrbalarmTheme {
                ScannerContent(
                    state = state,
                    onBack = {},
                    // Statt Kamerabild eine dunkle Fläche
                    cameraContent = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) },
                )
            }
        }
        captureScreenRoboImage(screenshotPath(name))
    }
}
