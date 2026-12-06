package de.urbalarm.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import de.urbalarm.qr.QrBitmapRenderer

// Zeigt einen QR-Code. Die Grafik wird klein erzeugt und ohne Glättung hochskaliert, so bleiben
// die Kanten scharf und es kostet kaum Rechenzeit.
@Composable
fun QrImage(
    payload: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(payload) { QrBitmapRenderer().render(payload, RENDER_SIZE_PX).asImageBitmap() }
    Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        filterQuality = FilterQuality.None,
        modifier = modifier,
    )
}

private const val RENDER_SIZE_PX = 256
