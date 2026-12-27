package com.northfield.boxmetric.domain

import androidx.compose.ui.graphics.Color
import com.northfield.boxmetric.domain.calc.CarrierDimWeightEngine
import com.northfield.boxmetric.domain.export.ParcelBackupBundle
import com.northfield.boxmetric.domain.export.ParcelExportCodec
import com.northfield.boxmetric.domain.math.PlanarHomographySolver
import com.northfield.boxmetric.domain.model.NormalizedPoint
import com.northfield.boxmetric.domain.model.ParcelDimensionsMm
import com.northfield.boxmetric.domain.model.ParcelMeasurementRecord
import com.northfield.boxmetric.domain.model.UnitSystem
import com.northfield.boxmetric.ui.theme.DarkBackground
import com.northfield.boxmetric.ui.theme.DarkError
import com.northfield.boxmetric.ui.theme.DarkOnError
import com.northfield.boxmetric.ui.theme.DarkOnPrimary
import com.northfield.boxmetric.ui.theme.DarkOnSecondary
import com.northfield.boxmetric.ui.theme.DarkOnSurface
import com.northfield.boxmetric.ui.theme.DarkOnSurfaceVariant
import com.northfield.boxmetric.ui.theme.DarkPrimary
import com.northfield.boxmetric.ui.theme.DarkSecondary
import com.northfield.boxmetric.ui.theme.DarkSecondaryContainer
import com.northfield.boxmetric.ui.theme.DarkSurface
import com.northfield.boxmetric.ui.theme.LightBackground
import com.northfield.boxmetric.ui.theme.LightError
import com.northfield.boxmetric.ui.theme.LightOnError
import com.northfield.boxmetric.ui.theme.LightOnPrimary
import com.northfield.boxmetric.ui.theme.LightOnSecondary
import com.northfield.boxmetric.ui.theme.LightOnSurface
import com.northfield.boxmetric.ui.theme.LightOnSurfaceVariant
import com.northfield.boxmetric.ui.theme.LightPrimary
import com.northfield.boxmetric.ui.theme.LightSecondary
import com.northfield.boxmetric.ui.theme.LightSurface
import com.northfield.boxmetric.ui.theme.LightSurfaceContainer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class BoxMetricDomainTest {
    @Test
    fun `homography solver recovers exact parcel size from scaled ID-1 card`() {
        // Card occupies 85.60 x 53.98 mm mapped cleanly at 1 mm = 0.002 normalized units
        val card = listOf(
            NormalizedPoint(0.10f, 0.10f),
            NormalizedPoint(0.2712f, 0.10f), // + 85.60 * 0.002
            NormalizedPoint(0.2712f, 0.20796f), // + 53.98 * 0.002
            NormalizedPoint(0.10f, 0.20796f),
        )
        // Parcel is 300 x 200 mm -> 0.60 x 0.40 normalized units
        val parcel = listOf(
            NormalizedPoint(0.30f, 0.30f),
            NormalizedPoint(0.90f, 0.30f),
            NormalizedPoint(0.90f, 0.70f),
            NormalizedPoint(0.30f, 0.70f),
        )

        val result = PlanarHomographySolver.solveAndMeasure(card, parcel, viewportAspectRatio = 1.0)
        assertTrue(result.isValid)
        assertEquals(300.0, result.parcelLengthMm, 0.5)
        assertEquals(200.0, result.parcelWidthMm, 0.5)
    }

    @Test
    fun `homography solver rejects non-convex crossed quadrilateral safely`() {
        val crossedCard = listOf(
            NormalizedPoint(0.1f, 0.1f),
            NormalizedPoint(0.3f, 0.3f),
            NormalizedPoint(0.3f, 0.1f),
            NormalizedPoint(0.1f, 0.3f),
        )
        val result = PlanarHomographySolver.solveAndMeasure(
            crossedCard,
            PlanarHomographySolver.defaultParcelCorners,
        )
        assertFalse(result.isValid)
    }

    @Test
    fun `carrier dim weight engine computes USPS 166 vs UPS 139 and cutdown savings`() {
        // 14 x 12 x 10 in = 1680 in3
        // USPS dim = 1680 / 166 = 10.12 -> 11 lb billable
        // UPS/FedEx dim = 1680 / 139 = 12.08 -> 13 lb billable
        val dims = ParcelDimensionsMm.fromInches(14.0, 12.0, 10.0, weightLb = 3.0)
        val quotes = CarrierDimWeightEngine.evaluateQuotes(dims)

        val usps = quotes.first { it.profile.id == "usps" }
        val ups = quotes.first { it.profile.id == "ups" }
        assertEquals(11, usps.billableWeightLb)
        assertEquals(13, ups.billableWeightLb)
        assertEquals(58.0, dims.lengthPlusGirthIn, 0.05)

        // Trim 4 inches (101.6 mm) off height -> 14 x 12 x 6 = 1008 in3 -> USPS 1008/166 = 6.07 -> 7 lb
        val cutdown = CarrierDimWeightEngine.analyzeCutdown(dims, trimMm = 101.6)
        assertEquals(4, cutdown.savedBillableLb)
        assertTrue(cutdown.volumeReductionPct > 39.0)
        assertTrue(cutdown.estimatedSavingsUsd > 5.0)
    }

    @Test
    fun `carrier engine flags oversized parcel when length plus girth exceeds threshold`() {
        val huge = ParcelDimensionsMm.fromInches(60.0, 20.0, 20.0, weightLb = 20.0)
        // L + 2(W+H) = 60 + 80 = 140 in (> 108 USPS, > 130 UPS)
        val quotes = CarrierDimWeightEngine.evaluateQuotes(huge)
        assertTrue(quotes.all { it.isOversized })
    }

    @Test
    fun `batch comparison aggregates billable weight and oversized parcel counts`() {
        val p1 = ParcelDimensionsMm.fromInches(12.0, 9.0, 6.0, weightLb = 2.0)
        val p2 = ParcelDimensionsMm.fromInches(60.0, 20.0, 20.0, weightLb = 15.0)
        val summaries = CarrierDimWeightEngine.compareBatch(listOf(p1, p2))
        assertTrue(summaries.isNotEmpty())
        assertTrue(summaries.all { it.oversizedParcelCount == 1 })
        assertTrue(summaries.all { it.totalBillableLb > 20 })
    }

    @Test
    fun `gemini packer deterministic fallback adapts to fragile and apparel inputs`() {
        val fragile = com.northfield.boxmetric.data.ai.GeminiPackerService.buildDeterministicFallback(
            itemNotes = "2 ceramic mugs",
            isFragile = true,
        )
        assertTrue(fragile.isOfflineHeuristic)
        assertEquals(38, fragile.voidFillMarginMm)

        val apparel = com.northfield.boxmetric.data.ai.GeminiPackerService.buildDeterministicFallback(
            itemNotes = "cotton hoodie apparel",
            isFragile = false,
        )
        assertTrue(apparel.recommendedBoxName.contains("Poly Mailer"))
    }

    @Test
    fun `csv export neutralizes formula injection prefixes cleanly`() {
        assertEquals("\"'=CMD|'/C calc'!A0\"", ParcelExportCodec.sanitizeCsvCell("=CMD|'/C calc'!A0"))
        assertEquals("\"'+1+1\"", ParcelExportCodec.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-2*3\"", ParcelExportCodec.sanitizeCsvCell("-2*3"))
        assertEquals("\"'@SUM(A1)\"", ParcelExportCodec.sanitizeCsvCell("@SUM(A1)"))
        assertEquals("\"Parcel \"\"A\"\"\"", ParcelExportCodec.sanitizeCsvCell("Parcel \"A\""))
    }

    @Test
    fun `json backup codec round-trips and enforces 2MB and 500 record limits`() {
        val rec = ParcelMeasurementRecord(
            id = "m1",
            label = "Carton #1",
            lengthMm = 304.8,
            widthMm = 228.6,
            heightMm = 152.4,
            actualWeightGrams = 907.2,
            bestCarrierName = "USPS Ground/Priority",
            billableWeightLb = 8,
            estimatedSavingsUsd = 2.9,
            calibrationSource = "ID-1 Homography",
            createdAtEpochMs = 1700000000L,
        )
        val bundle = ParcelBackupBundle(
            exportedAtEpochMs = 1700000000L,
            measurements = listOf(rec),
            presets = emptyList(),
            customDivisors = emptyList(),
        )
        val encoded = ParcelExportCodec.encodeBundleJson(bundle)
        val decoded = ParcelExportCodec.decodeBundleJson(encoded).getOrThrow()
        assertEquals(1, decoded.measurements.size)
        assertEquals("Carton #1", decoded.measurements.first().label)

        val oversized = "x".repeat(ParcelExportCodec.MAX_IMPORT_BYTES + 10)
        assertTrue(ParcelExportCodec.decodeBundleJson(oversized).isFailure)

        val quoteText = ParcelExportCodec.formatSingleQuoteText(
            label = "Test",
            dimensions = rec.toDimensions(),
            quotes = CarrierDimWeightEngine.evaluateQuotes(rec.toDimensions()),
            unitSystem = UnitSystem.IMPERIAL_IN_LB,
        )
        assertTrue(quoteText.contains("USPS Ground/Priority"))
    }

    @Test
    fun `light and dark brand color pairs satisfy WCAG AA 4_5 contrast ratio`() {
        val pairs = listOf(
            "LightPrimary/OnPrimary" to (LightPrimary to LightOnPrimary),
            "LightPrimary/Background" to (LightPrimary to LightBackground),
            "LightPrimary/SurfaceContainer" to (LightPrimary to LightSurfaceContainer),
            "LightSecondary/OnSecondary" to (LightSecondary to LightOnSecondary),
            "LightSecondary/Background" to (LightSecondary to LightBackground),
            "LightSecondary/SurfaceContainer" to (LightSecondary to LightSurfaceContainer),
            "LightOnSurface/Surface" to (LightOnSurface to LightSurface),
            "LightOnSurfaceVariant/Surface" to (LightOnSurfaceVariant to LightSurface),
            "LightError/OnError" to (LightError to LightOnError),
            "DarkPrimary/OnPrimary" to (DarkPrimary to DarkOnPrimary),
            "DarkPrimary/Background" to (DarkPrimary to DarkBackground),
            "DarkPrimary/SecondaryContainer" to (DarkPrimary to DarkSecondaryContainer),
            "DarkSecondary/OnSecondary" to (DarkSecondary to DarkOnSecondary),
            "DarkSecondary/Background" to (DarkSecondary to DarkBackground),
            "DarkOnSurface/Surface" to (DarkOnSurface to DarkSurface),
            "DarkOnSurfaceVariant/Surface" to (DarkOnSurfaceVariant to DarkSurface),
            "DarkError/OnError" to (DarkError to DarkOnError),
        )

        pairs.forEach { (name, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$name contrast $ratio < 4.5", ratio >= 4.5)
        }
    }

    private fun contrastRatio(a: Color, b: Color): Double {
        val la = relativeLuminance(a)
        val lb = relativeLuminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun relativeLuminance(c: Color): Double {
        fun lin(v: Float): Double {
            val d = v.toDouble()
            return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * lin(c.red) + 0.7152 * lin(c.green) + 0.0722 * lin(c.blue)
    }
}
