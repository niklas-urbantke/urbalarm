package de.urbalarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val DarkColors = darkColorScheme(
    primary = Palette.Amber,
    onPrimary = Palette.Night,
    primaryContainer = Palette.AmberDeep,
    onPrimaryContainer = Palette.Amber,
    secondary = Palette.Teal,
    onSecondary = Palette.Night,
    secondaryContainer = Palette.TealDeep,
    onSecondaryContainer = Palette.Teal,
    background = Palette.Night,
    onBackground = Palette.Snow,
    surface = Palette.Night,
    onSurface = Palette.Snow,
    surfaceVariant = Palette.NightHigh,
    onSurfaceVariant = Palette.Mist,
    surfaceContainerLowest = Palette.Night,
    surfaceContainerLow = Palette.NightRaised,
    surfaceContainer = Palette.NightRaised,
    surfaceContainerHigh = Palette.NightHigh,
    surfaceContainerHighest = Palette.NightHigh,
    outline = Palette.Outline,
    outlineVariant = Palette.Outline,
    error = Palette.Error,
    onError = Palette.Night,
    errorContainer = Palette.ErrorDeep,
    onErrorContainer = Palette.Error,
)

// Die App ist bewusst immer dunkel, unabhängig von der Systemeinstellung.
@Composable
fun UrbalarmTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalExtendedColors provides DarkExtendedColors,
        LocalExtendedTypography provides AppExtendedTypography,
    ) {
        MaterialTheme(
            colorScheme = DarkColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

// Zugriff auf die erweiterten Theme-Werte, analog zu MaterialTheme.colorScheme.
object UrbalarmTheme {
    val extendedColors: ExtendedColors
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current

    val extendedTypography: ExtendedTypography
        @Composable @ReadOnlyComposable get() = LocalExtendedTypography.current
}
