package de.urbalarm.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.urbalarm.domain.location.GeoPoint
import de.urbalarm.domain.location.HomeLocation
import de.urbalarm.setup.Protection
import de.urbalarm.ui.screens.settings.LocationAccess
import de.urbalarm.ui.screens.settings.SettingsActions
import de.urbalarm.ui.screens.settings.SettingsContent
import de.urbalarm.ui.screens.settings.SettingsUiState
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
class SettingsScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun protectionOverview() {
        val state = SettingsUiState(
            protections = mapOf(Protection.FullScreen to true, Protection.Overlay to true, Protection.Accessibility to false, Protection.DeviceAdmin to false),
        )
        composeRule.setContent { UrbalarmTheme { SettingsContent(state = state, actions = SettingsActions()) } }
        captureScreenRoboImage(screenshotPath("11_settings_protection"))
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun homeLocation() {
        val state = SettingsUiState(
            protections = Protection.entries.associateWith { true },
            home = HomeLocation(GeoPoint(50.9413, 6.9583), label = "Domkloster 4, Köln"),
            locationAccess = LocationAccess.Always,
        )
        composeRule.setContent { UrbalarmTheme { SettingsContent(state = state, actions = SettingsActions()) } }
        captureScreenRoboImage(screenshotPath("14_settings_home"))
    }
}
