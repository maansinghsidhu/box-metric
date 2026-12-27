package com.northfield.boxmetric.data.export

import android.content.Context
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

object PackingSlipPdfWriter {
    suspend fun writePackingSlipPdf(
        context: Context,
        label: String,
        dimensions: ParcelDimensionsMm,
        quotes: List<CarrierQuote>,
        cutdown: CutdownAnalysis,
        unitSystem: UnitSystem,
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "boxmetric-packing-slip-${System.currentTimeMillis()}.pdf")

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val accentPaint = Paint().apply {
            color = Color.rgb(232, 93, 4)
            style = Paint.Style.FILL
        }
        val headerPaint = Paint().apply {
            color = Color.rgb(24, 28, 32)
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = Color.rgb(74, 82, 90)
            textSize = 11f
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(24, 28, 32)
            textSize = 12f
            isAntiAlias = true
        }
        val monoPaint = Paint().apply {
            color = Color.rgb(24, 28, 32)
            textSize = 11f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }

        // Top industrial stripe
        canvas.drawRect(0f, 0f, 595f, 10f, accentPaint)

        var y = 48f
        canvas.drawText("BOXMETRIC · PARCEL SPEC & SURCHARGE AUDIT", 40f, y, headerPaint)
        y += 20f
        canvas.drawText("Northfield Software LTD · ISO/IEC 7810 ID-1 Optical Calibration", 40f, y, subPaint)
        y += 28f

        canvas.drawText("Parcel Reference: $label", 40f, y, bodyPaint)
        y += 20f

        val dimLine = if (unitSystem == UnitSystem.IMPERIAL_IN_LB) {
            String.format(
                Locale.US,
                "Measured: %.2f x %.2f x %.2f in  |  Volume: %.1f in3  |  L+Girth: %.1f in",
                dimensions.lengthIn,
                dimensions.widthIn,
                dimensions.heightIn,
                dimensions.cubicInches,
                dimensions.lengthPlusGirthIn,
            )
        } else {
            String.format(
                Locale.US,
                "Measured: %.1f x %.1f x %.1f cm  |  Volume: %.2f L  |  L+Girth: %.1f cm",
                dimensions.lengthCm,
                dimensions.widthCm,
                dimensions.heightCm,
                dimensions.liters,
                dimensions.lengthPlusGirthCm,
            )
        }
        canvas.drawText(dimLine, 40f, y, monoPaint)
        y += 28f

        canvas.drawText("CARRIER DIMENSIONAL WEIGHT MATRIX", 40f, y, headerPaint.apply { textSize = 14f })
        y += 18f
        quotes.forEach { q ->
            val row = String.format(
                Locale.US,
                "%-22s  Div:%3.0f  Dim:%.1f lb  Bill:%2d lb  Est:$%.2f %s",
                q.profile.name,
                q.profile.divisorImperial,
                q.dimWeightLb,
                q.billableWeightLb,
                q.estimatedCostUsd,
                if (q.isOversized) "[OVERSIZE]" else "[OK]",
            )
            canvas.drawText(row, 40f, y, monoPaint)
            y += 18f
        }

        y += 18f
        canvas.drawText("HEIGHT-TRIM CUTDOWN OPTIMIZATION", 40f, y, headerPaint)
        y += 18f
        canvas.drawText(
            String.format(
                Locale.US,
                "Trim: %.1f mm (%.2f in) -> Volume -%.1f%% | Saved %d billable lb ($%.2f est.)",
                cutdown.trimMm,
                cutdown.trimMm / 25.4,
                cutdown.volumeReductionPct,
                cutdown.savedBillableLb,
                cutdown.estimatedSavingsUsd,
            ),
            40f,
            y,
            monoPaint,
        )

        pdf.finishPage(page)
        FileOutputStream(outFile).use { stream ->
            pdf.writeTo(stream)
        }
        pdf.close()
        outFile
    }
}
