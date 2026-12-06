package de.urbalarm.qr

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.graphics.withTranslation
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.R
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import java.io.OutputStream
import javax.inject.Inject

// Erzeugt das Druck-PDF: zwei Orte pro A4-Seite mit Schnittlinie, der Master-Code bekommt eine
// eigene Seite, damit man ihn getrennt verstecken kann.
class PrintSheetExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val qrRenderer: QrBitmapRenderer,
) {

    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PrintSheetStyle.TEXT
        textSize = PrintSheetStyle.TITLE_SIZE
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    private val hintPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PrintSheetStyle.MUTED_TEXT
        textSize = PrintSheetStyle.HINT_SIZE
        textAlign = Paint.Align.CENTER
    }
    private val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PrintSheetStyle.TEXT
        textSize = PrintSheetStyle.BODY_SIZE
    }
    private val cutPaint = Paint().apply {
        color = PrintSheetStyle.CUT_LINE
        strokeWidth = PrintSheetStyle.CUT_LINE_WIDTH
        pathEffect = DashPathEffect(floatArrayOf(PrintSheetStyle.CUT_DASH, PrintSheetStyle.CUT_DASH), 0f)
    }

    // Schreibt direkt in eine vom Nutzer gewählte Datei (Storage Access Framework).
    fun exportTo(uri: Uri, stations: List<Station>, masterCode: MasterCode) {
        val output = context.contentResolver.openOutputStream(uri) ?: error("Datei lässt sich nicht öffnen: $uri")
        output.use { export(stations, masterCode, it) }
    }

    fun export(stations: List<Station>, masterCode: MasterCode, output: OutputStream) {
        val document = PdfDocument()
        var pageNumber = 1

        stations.chunked(STATIONS_PER_PAGE).forEach { pair ->
            val page = document.startPage(pageInfo(pageNumber++))
            drawStationPage(page.canvas, pair)
            document.finishPage(page)
        }

        val masterPage = document.startPage(pageInfo(pageNumber))
        drawMasterPage(masterPage.canvas, masterCode)
        document.finishPage(masterPage)

        document.writeTo(output)
        document.close()
    }

    private fun pageInfo(number: Int) =
        PdfDocument.PageInfo.Builder(PrintSheetStyle.PAGE_WIDTH, PrintSheetStyle.PAGE_HEIGHT, number).create()

    private fun drawStationPage(canvas: Canvas, stations: List<Station>) {
        val halfHeight = PrintSheetStyle.PAGE_HEIGHT / 2f
        stations.forEachIndexed { index, station ->
            drawCodeBlock(
                canvas = canvas,
                top = index * halfHeight,
                height = halfHeight,
                title = station.name,
                hint = context.getString(R.string.print_station_hint),
                payload = QrPayloadCodec.encode(station),
            )
        }
        if (stations.size == STATIONS_PER_PAGE) {
            canvas.drawLine(PrintSheetStyle.PAGE_MARGIN, halfHeight, PrintSheetStyle.PAGE_WIDTH - PrintSheetStyle.PAGE_MARGIN, halfHeight, cutPaint)
        }
    }

    private fun drawMasterPage(canvas: Canvas, masterCode: MasterCode) {
        val blockHeight = PrintSheetStyle.PAGE_HEIGHT / 2f
        drawCodeBlock(
            canvas = canvas,
            top = 0f,
            height = blockHeight,
            title = context.getString(R.string.print_master_title),
            hint = context.getString(R.string.print_master_hint),
            payload = QrPayloadCodec.encode(masterCode),
        )

        // Erklärtext unter dem Code, mit Zeilenumbruch
        val textWidth = (PrintSheetStyle.PAGE_WIDTH - 2 * PrintSheetStyle.PAGE_MARGIN).toInt()
        val text = context.getString(R.string.print_master_explanation)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, bodyPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        canvas.withTranslation(PrintSheetStyle.PAGE_MARGIN, blockHeight + PrintSheetStyle.PAGE_MARGIN) {
            layout.draw(this)
        }
    }

    private fun drawCodeBlock(canvas: Canvas, top: Float, height: Float, title: String, hint: String, payload: String) {
        val centerX = PrintSheetStyle.PAGE_WIDTH / 2f
        val qrSize = PrintSheetStyle.QR_SIZE.toFloat()
        val contentHeight = PrintSheetStyle.TITLE_SIZE + PrintSheetStyle.TITLE_GAP + qrSize +
            PrintSheetStyle.HINT_GAP + PrintSheetStyle.HINT_SIZE
        var y = top + (height - contentHeight) / 2f

        y += PrintSheetStyle.TITLE_SIZE
        canvas.drawText(title, centerX, y, titlePaint)
        y += PrintSheetStyle.TITLE_GAP

        val bitmap = qrRenderer.render(payload, PrintSheetStyle.QR_SIZE * QR_OVERSAMPLING)
        canvas.drawBitmap(bitmap, null, RectF(centerX - qrSize / 2f, y, centerX + qrSize / 2f, y + qrSize), null)
        bitmap.recycle()
        y += qrSize + PrintSheetStyle.HINT_GAP + PrintSheetStyle.HINT_SIZE

        canvas.drawText(hint, centerX, y, hintPaint)
    }

    private companion object {
        const val STATIONS_PER_PAGE = 2

        // Bitmap höher auflösen als die Seitenpunkte, damit der Druck scharf wird
        const val QR_OVERSAMPLING = 4
    }
}
