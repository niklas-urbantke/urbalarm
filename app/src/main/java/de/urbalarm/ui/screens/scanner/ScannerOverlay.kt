package de.urbalarm.ui.screens.scanner

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

// Zustand des Zielrahmens, unabhängig davon, welcher Bildschirm ihn zeigt
enum class ScannerFrame { Idle, Checking, Success, Hint, Error }

// Zielrahmen in der Bildmitte. Die Farbe zeigt, was gerade passiert.
@Composable
fun ScannerOverlay(frame: ScannerFrame, modifier: Modifier = Modifier) {
    val frameColor = colorFor(frame)
    Canvas(modifier = modifier.fillMaxSize()) {
        val side = Dimens.scannerFrameSize.toPx().coerceAtMost(minOf(size.width, size.height) * FRAME_FILL)
        val radius = Dimens.scannerFrameRadius.toPx()
        drawRoundRect(
            color = frameColor,
            topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
            size = Size(side, side),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = Dimens.borderThick.toPx()),
        )
    }
}

fun ScanPhase.toFrame(): ScannerFrame = when (this) {
    ScanPhase.Searching -> ScannerFrame.Idle
    is ScanPhase.Checking -> ScannerFrame.Checking
    is ScanPhase.Feedback -> when (feedback) {
        is ScanFeedback.Accepted, is ScanFeedback.Calibrated, is ScanFeedback.Imported -> ScannerFrame.Success
        is ScanFeedback.TooFar, is ScanFeedback.NoTorch, is ScanFeedback.AlreadyActive -> ScannerFrame.Hint
        else -> ScannerFrame.Error
    }
}

@Composable
private fun colorFor(frame: ScannerFrame): Color = when (frame) {
    ScannerFrame.Idle -> MaterialTheme.colorScheme.onSurface
    ScannerFrame.Checking, ScannerFrame.Hint -> MaterialTheme.colorScheme.primary
    ScannerFrame.Success -> UrbalarmTheme.extendedColors.success
    ScannerFrame.Error -> MaterialTheme.colorScheme.error
}

// Auf kleinen Kamera-Flächen darf der Rahmen nicht über den Rand ragen
private const val FRAME_FILL = 0.85f
