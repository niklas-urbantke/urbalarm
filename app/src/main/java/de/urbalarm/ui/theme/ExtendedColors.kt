package de.urbalarm.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Farben, für die Material 3 keinen passenden Slot hat.
@Immutable
data class ExtendedColors(
    val ringingBackground: Color,
    val ringingContent: Color,
    val cooldownBackground: Color,
    val cooldownContent: Color,
    val success: Color,
    val successContainer: Color,
    val mutedContent: Color,
    val qrBackground: Color,
)

internal val DarkExtendedColors = ExtendedColors(
    ringingBackground = Palette.Alarm,
    ringingContent = Palette.Snow,
    cooldownBackground = Palette.CalmDeep,
    cooldownContent = Palette.Snow,
    success = Palette.CalmBright,
    successContainer = Palette.CalmDeep,
    mutedContent = Palette.Mist,
    qrBackground = Palette.Snow,
)

internal val LocalExtendedColors = staticCompositionLocalOf { DarkExtendedColors }
