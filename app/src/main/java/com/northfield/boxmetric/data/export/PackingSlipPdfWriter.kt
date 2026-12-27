package com.northfield.boxmetric.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.boxmetric.domain.model.CarrierQuote
import com.northfield.boxmetric.domain.model.CutdownAnalysis
import com.northfield.boxmetric.domain.model.ParcelDimensionsMm
import com.northfield.boxmetric.domain.model.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

data class PackingSlipRequest(
    val label: String,
    val dimensions: ParcelDimensionsMm,
    val quotes: List<CarrierQuote>,
    val cutdown: CutdownAnalysis,
    val unitSystem: UnitSystem,
)

private class SlipPaints {
    val accent = Paint().apply {
        color = Color.rgb(232, 93, 4)
        style = Paint.Style.FILL
    }
    val header = Paint().apply {
        color = Color.rgb(24, 28, 32)
        textSize = 20f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    val sectionHeader = Paint(header).apply { textSize = 14f }
    val sub = Paint().apply {
        color = Color.rgb(74, 82, 90)
        textSize = 11f
        isAntiAlias = true
    }
    val body = Paint().apply {
        color = Color.rgb(24, 28, 32)
        textSize = 12f
        isAntiAlias = true
    }
    val mono = Paint().apply {
        color = Color.rgb(24, 28, 32)
        textSize = 11f
        typeface = Typeface.MONOSPACE
        isAntiAlias = true
    }
}

object PackingSlipPdfWriter {
    suspend fun writePackingSlipPdf(
        context: Context,
        request: PackingSlipRequest,
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "boxmetric-packing-slip-${System.currentTimeMillis()}.pdf")

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val paints = SlipPaints()

        val nextY = drawHeaderAndDims(page.canvas, request, paints)
        val afterCarriersY = drawCarrierMatrix(page.canvas, request.quotes, paints, nextY)
        drawCutdownBlock(page.canvas, request.cutdown, paints, afterCarriersY)

        pdf.finishPage(page)
        FileOutputStream(outFile).use { stream -> pdf.writeTo(stream) }
        pdf.close()
        outFile
    }

    private fun drawHeaderAndDims(
        canvas: Canvas,
        request: PackingSlipRequest,
        paints: SlipPaints,
    ): Float {
        canvas.drawRect(0f, 0f, 595f, 10f, paints.accent)
        var y = 48f
        canvas.drawText("BOXMETRIC · PARCEL SPEC & SURCHARGE AUDIT", 40f, y, paints.header)
        y += 20f
        canvas.drawText("Northfield Software LTD · ISO/IEC 7810 ID-1 Optical Calibration", 40f, y, paints.sub)
        y += 28f
        canvas.drawText("Parcel Reference: ${request.label}", 40f, y, paints.body)
        y += 20f

        val d = request.dimensions
        val dimLine = if (request.unitSystem == UnitSystem.IMPERIAL_IN_LB) {
            String.format(
                Locale.US,
                "Measured: %.2f x %.2f x %.2f in | Vol: %.1f in3 | L+G: %.1f in",
                d.lengthIn,
                d.widthIn,
                d.heightIn,
                d.cubicInches,
                d.lengthPlusGirthIn,
            )
        } else {
            String.format(
                Locale.US,
                "Measured: %.1f x %.1f x %.1f cm | Vol: %.2f L | L+G: %.1f cm",
                d.lengthCm,
                d.widthCm,
                d.heightCm,
                d.liters,
                d.lengthPlusGirthCm,
            )
        }
        canvas.drawText(dimLine, 40f, y, paints.mono)
        return y + 28f
    }

    private fun drawCarrierMatrix(
        canvas: Canvas,
        quotes: List<CarrierQuote>,
        paints: SlipPaints,
        startY: Float,
    ): Float {
        var y = startY
        canvas.drawText("CARRIER DIMENSIONAL WEIGHT MATRIX", 40f, y, paints.sectionHeader)
        y += 18f
        quotes.forEach { q ->
            val row = String.format(
                Locale.US,
                "%-22s Div:%3.0f Dim:%.1f lb Bill:%2d lb Est:$%.2f %s",
                q.profile.name,
                q.profile.divisorImperial,
                q.dimWeightLb,
                q.billableWeightLb,
                q.estimatedCostUsd,
                if (q.isOversized) "[OVERSIZE]" else "[OK]",
            )
            canvas.drawText(row, 40f, y, paints.mono)
            y += 18f
        }
        return y + 18f
    }

    private fun drawCutdownBlock(
        canvas: Canvas,
        cutdown: CutdownAnalysis,
        paints: SlipPaints,
        startY: Float,
    ) {
        var y = startY
        canvas.drawText("HEIGHT-TRIM CUTDOWN OPTIMIZATION", 40f, y, paints.sectionHeader)
        y += 18f
        canvas.drawText(
            String.format(
                Locale.US,
                "Trim: %.1f mm (%.2f in) -> Vol -%.1f%% | Saved %d lb ($%.2f est.)",
                cutdown.trimMm,
                cutdown.trimMm / 25.4,
                cutdown.volumeReductionPct,
                cutdown.savedBillableLb,
                cutdown.estimatedSavingsUsd,
            ),
            40f,
            y,
            paints.mono,
        )
    }
}
