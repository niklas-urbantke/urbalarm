package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.ui.screens.licenses.LicensesScreen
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
class LicensesScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    // Die Liste kommt aus der beim Build erzeugten aboutlibraries.json, also den echten Abhängigkeiten
    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun licenses() {
        composeRule.setContent { UrbalarmTheme { LicensesScreen(onBack = {}) } }
        // Die Liste lädt asynchron, erst aufnehmen, wenn Einträge da sind
        composeRule.waitUntil(timeoutMillis = LOAD_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Apache", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        captureScreenRoboImage(screenshotPath("17_licenses"))
    }

    private companion object {
        const val LOAD_TIMEOUT_MS = 10_000L
    }
}
