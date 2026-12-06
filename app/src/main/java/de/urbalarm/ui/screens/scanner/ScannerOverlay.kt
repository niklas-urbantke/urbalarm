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

// Zielrahmen in der Bildmitte. Die Farbe zeigt, was gerade passiert.
@Composable
fun ScannerOverlay(phase: ScanPhase, modifier: Modifier = Modifier) {
    val frameColor = frameColorFor(phase)
    Canvas(modifier = modifier.fillMaxSize()) {
        val side = Dimens.scannerFrameSize.toPx()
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

@Composable
private fun frameColorFor(phase: ScanPhase): Color = when (phase) {
    ScanPhase.Searching -> MaterialTheme.colorScheme.onSurface
    is ScanPhase.Checking -> MaterialTheme.colorScheme.primary
    is ScanPhase.Feedback -> when (phase.feedback) {
        is ScanFeedback.Accepted, is ScanFeedback.Calibrated -> UrbalarmTheme.extendedColors.success
        is ScanFeedback.TooFar, is ScanFeedback.NoTorch -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.error
    }
}
