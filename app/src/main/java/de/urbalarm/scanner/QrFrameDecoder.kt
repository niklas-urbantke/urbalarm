package de.urbalarm.scanner

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import kotlin.math.roundToInt

// Erkennt QR-Codes in der Helligkeitsebene eines Kamerabilds mit ZXing. Reines Kotlin ohne
// Android, damit es sich mit erzeugten Bildern testen lässt. Ersetzt ML Kit, die App bleibt so
// vollständig quelloffen und sendet nichts an Google.
class QrFrameDecoder {

    // Bereich des Codes im Bild, in Pixeln des Rohbilds
    data class Region(val left: Int, val top: Int, val right: Int, val bottom: Int)

    data class Decoded(val text: String, val region: Region)

    private val reader = QRCodeReader()
    private val hints = mapOf(
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
        DecodeHintType.TRY_HARDER to true,
    )

    // luminance: Y-Ebene, zeilenweise mit rowStride Bytes pro Zeile
    fun decode(luminance: ByteArray, width: Int, height: Int, rowStride: Int): Decoded? {
        val source = PlanarYUVLuminanceSource(luminance, rowStride, height, 0, 0, width, height, false)
        val result = try {
            reader.decode(BinaryBitmap(HybridBinarizer(source)), hints)
        } catch (_: NotFoundException) {
            return null
        } catch (_: ReaderException) {
            return null
        } finally {
            reader.reset()
        }
        val points = result.resultPoints?.filterNotNull().orEmpty()
        if (points.size < MIN_POINTS) return null
        return Decoded(result.text, regionAround(points.map { it.x to it.y }, width, height))
    }

    // ZXing liefert die Mittelpunkte der Suchmuster, die liegen gut drei Module innerhalb der
    // Ecken. Der Bereich wird deshalb um einen Anteil vergrößert, damit der ganze Code drin ist.
    private fun regionAround(points: List<Pair<Float, Float>>, width: Int, height: Int): Region {
        val minX = points.minOf { it.first }
        val maxX = points.maxOf { it.first }
        val minY = points.minOf { it.second }
        val maxY = points.maxOf { it.second }
        val padX = (maxX - minX) * PADDING_FRACTION
        val padY = (maxY - minY) * PADDING_FRACTION
        return Region(
            left = (minX - padX).roundToInt().coerceIn(0, width),
            top = (minY - padY).roundToInt().coerceIn(0, height),
            right = (maxX + padX).roundToInt().coerceIn(0, width),
            bottom = (maxY + padY).roundToInt().coerceIn(0, height),
        )
    }

    private companion object {
        const val MIN_POINTS = 3
        const val PADDING_FRACTION = 0.2f
    }
}
