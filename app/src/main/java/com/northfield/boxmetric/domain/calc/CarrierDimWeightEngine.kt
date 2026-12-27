package com.northfield.boxmetric.domain.calc

import com.northfield.boxmetric.domain.model.BatchParcelSummary
import com.northfield.boxmetric.domain.model.CarrierDivisorProfile
import com.northfield.boxmetric.domain.model.CarrierQuote
import com.northfield.boxmetric.domain.model.CutdownAnalysis
import com.northfield.boxmetric.domain.model.ParcelDimensionsMm
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.round

object CarrierDimWeightEngine {
    val defaultCarriers: List<CarrierDivisorProfile> = listOf(
        CarrierDivisorProfile(
            id = "usps",
            name = "USPS Ground/Priority",
            divisorImperial = 166.0,
            divisorMetric = 6000.0,
            maxLengthPlusGirthIn = 108.0,
            oversizeThresholdIn = 108.0,
            baseRatePerLbUsd = 1.45,
            oversizeSurchargeUsd = 18.0,
        ),
        CarrierDivisorProfile(
            id = "ups",
            name = "UPS Ground",
            divisorImperial = 139.0,
            divisorMetric = 5000.0,
            maxLengthPlusGirthIn = 165.0,
            oversizeThresholdIn = 130.0,
            baseRatePerLbUsd = 1.65,
            oversizeSurchargeUsd = 24.0,
        ),
        CarrierDivisorProfile(
            id = "fedex",
            name = "FedEx Home/Ground",
            divisorImperial = 139.0,
            divisorMetric = 5000.0,
            maxLengthPlusGirthIn = 165.0,
            oversizeThresholdIn = 130.0,
            baseRatePerLbUsd = 1.68,
            oversizeSurchargeUsd = 24.0,
        ),
        CarrierDivisorProfile(
            id = "intl",
            name = "International Express",
            divisorImperial = 139.0,
            divisorMetric = 5000.0,
            maxLengthPlusGirthIn = 118.0,
            oversizeThresholdIn = 118.0,
            baseRatePerLbUsd = 3.25,
            oversizeSurchargeUsd = 35.0,
        ),
    )

    fun evaluateQuotes(
        dimensions: ParcelDimensionsMm,
        carriers: List<CarrierDivisorProfile> = defaultCarriers,
    ): List<CarrierQuote> {
        val safe = dimensions.sanitized()
        val volumeIn3 = safe.cubicInches
        val volumeCm3 = safe.cubicCm
        val lPlusGirth = safe.lengthPlusGirthIn

        return carriers.map { profile ->
            val dimLb = volumeIn3 / profile.divisorImperial.coerceAtLeast(1.0)
            val dimKg = volumeCm3 / profile.divisorMetric.coerceAtLeast(100.0)
            val billableLb = ceil(max(safe.actualWeightLb, dimLb)).toInt().coerceAtLeast(1)
            val billableKg = ceil(max(safe.actualWeightKg, dimKg) * 2.0) / 2.0

            val isOversized = lPlusGirth > profile.oversizeThresholdIn
            val exceedsMax = lPlusGirth > profile.maxLengthPlusGirthIn
            val baseCost = 4.95 + billableLb * profile.baseRatePerLbUsd
            val surcharge = if (isOversized) profile.oversizeSurchargeUsd else 0.0
            val totalCost = round((baseCost + surcharge) * 100.0) / 100.0

            CarrierQuote(
                profile = profile,
                dimWeightLb = dimLb,
                dimWeightKg = dimKg,
                billableWeightLb = billableLb,
                billableWeightKg = billableKg,
                lengthPlusGirthIn = lPlusGirth,
                isOversized = isOversized,
                exceedsMaxLimit = exceedsMax,
                estimatedCostUsd = totalCost,
            )
        }.sortedBy { it.estimatedCostUsd }
    }

    fun analyzeCutdown(
        dimensions: ParcelDimensionsMm,
        trimMm: Double,
        carriers: List<CarrierDivisorProfile> = defaultCarriers,
    ): CutdownAnalysis {
        val safe = dimensions.sanitized()
        val clampedTrim = trimMm.coerceIn(0.0, (safe.heightMm - ParcelDimensionsMm.MIN_DIM_MM).coerceAtLeast(0.0))
        val trimmed = safe.copy(heightMm = safe.heightMm - clampedTrim).sanitized()

        val origQuotes = evaluateQuotes(safe, carriers)
        val trimQuotes = evaluateQuotes(trimmed, carriers)
        val origBest = origQuotes.first()
        val trimBest = trimQuotes.first()

        val origVol = safe.cubicInches
        val trimVol = trimmed.cubicInches
        val volPct = if (origVol > 0.0) ((origVol - trimVol) / origVol) * 100.0 else 0.0
        val savedLb = (origBest.billableWeightLb - trimBest.billableWeightLb).coerceAtLeast(0)
        val savedUsd = round((origBest.estimatedCostUsd - trimBest.estimatedCostUsd).coerceAtLeast(0.0) * 100.0) / 100.0

        return CutdownAnalysis(
            trimMm = clampedTrim,
            originalDimensions = safe,
            trimmedDimensions = trimmed,
            originalVolumeIn3 = origVol,
            trimmedVolumeIn3 = trimVol,
            volumeReductionPct = volPct,
            originalBestQuote = origBest,
            trimmedBestQuote = trimBest,
            savedBillableLb = savedLb,
            estimatedSavingsUsd = savedUsd,
        )
    }

    fun compareBatch(
        parcels: List<ParcelDimensionsMm>,
        carriers: List<CarrierDivisorProfile> = defaultCarriers,
    ): List<BatchParcelSummary> {
        if (parcels.isEmpty()) return emptyList()
        return carriers.map { carrier ->
            var totalLb = 0
            var oversizedCount = 0
            var totalUsd = 0.0
            for (parcel in parcels) {
                val quote = evaluateQuotes(parcel, listOf(carrier)).first()
                totalLb += quote.billableWeightLb
                if (quote.isOversized) oversizedCount++
                totalUsd += quote.estimatedCostUsd
            }
            BatchParcelSummary(
                carrierName = carrier.name,
                totalBillableLb = totalLb,
                oversizedParcelCount = oversizedCount,
                totalEstimatedCostUsd = round(totalUsd * 100.0) / 100.0,
            )
        }.sortedBy { it.totalEstimatedCostUsd }
    }
}
