package com.northfield.boxmetric.domain.model

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.min

enum class UnitSystem {
    IMPERIAL_IN_LB,
    METRIC_CM_KG,
}

@Serializable
data class ParcelDimensionsMm(
    val lengthMm: Double,
    val widthMm: Double,
    val heightMm: Double,
    val actualWeightGrams: Double = 907.185, // default 2.0 lb
) {
    val lengthIn: Double get() = lengthMm / MM_PER_INCH
    val widthIn: Double get() = widthMm / MM_PER_INCH
    val heightIn: Double get() = heightMm / MM_PER_INCH

    val lengthCm: Double get() = lengthMm / 10.0
    val widthCm: Double get() = widthMm / 10.0
    val heightCm: Double get() = heightMm / 10.0

    val actualWeightLb: Double get() = actualWeightGrams / GRAMS_PER_LB
    val actualWeightKg: Double get() = actualWeightGrams / 1000.0

    val cubicInches: Double get() = lengthIn * widthIn * heightIn
    val cubicCm: Double get() = lengthCm * widthCm * heightCm
    val liters: Double get() = cubicCm / 1000.0

    /**
     * Carriers define Length as the longest edge, Width as the middle edge, and Height as the shortest edge.
     */
    fun canonicalSortedMm(): Triple<Double, Double, Double> {
        val sorted = listOf(lengthMm, widthMm, heightMm).sortedDescending()
        return Triple(sorted[0], sorted[1], sorted[2])
    }

    val girthIn: Double
        get() {
            val (_, w, h) = canonicalSortedMm()
            return 2.0 * (w / MM_PER_INCH + h / MM_PER_INCH)
        }

    val lengthPlusGirthIn: Double
        get() {
            val (l, w, h) = canonicalSortedMm()
            return (l + 2.0 * (w + h)) / MM_PER_INCH
        }

    val lengthPlusGirthCm: Double
        get() {
            val (l, w, h) = canonicalSortedMm()
            return (l + 2.0 * (w + h)) / 10.0
        }

    fun sanitized(): ParcelDimensionsMm = copy(
        lengthMm = lengthMm.coerceIn(MIN_DIM_MM, MAX_DIM_MM),
        widthMm = widthMm.coerceIn(MIN_DIM_MM, MAX_DIM_MM),
        heightMm = heightMm.coerceIn(MIN_DIM_MM, MAX_DIM_MM),
        actualWeightGrams = max(10.0, min(actualWeightGrams, 100_000.0)),
    )

    companion object {
        const val MM_PER_INCH = 25.4
        const val GRAMS_PER_LB = 453.59237
        const val MIN_DIM_MM = 10.0
        const val MAX_DIM_MM = 3000.0

        fun fromInches(
            lengthIn: Double,
            widthIn: Double,
            heightIn: Double,
            weightLb: Double = 2.0,
        ): ParcelDimensionsMm = ParcelDimensionsMm(
            lengthMm = lengthIn * MM_PER_INCH,
            widthMm = widthIn * MM_PER_INCH,
            heightMm = heightIn * MM_PER_INCH,
            actualWeightGrams = weightLb * GRAMS_PER_LB,
        ).sanitized()
    }
}

@Serializable
data class CarrierDivisorProfile(
    val id: String,
    val name: String,
    val divisorImperial: Double,
    val divisorMetric: Double,
    val maxLengthPlusGirthIn: Double,
    val oversizeThresholdIn: Double,
    val baseRatePerLbUsd: Double,
    val oversizeSurchargeUsd: Double,
    val isCustom: Boolean = false,
)

data class CarrierQuote(
    val profile: CarrierDivisorProfile,
    val dimWeightLb: Double,
    val dimWeightKg: Double,
    val billableWeightLb: Int,
    val billableWeightKg: Double,
    val lengthPlusGirthIn: Double,
    val isOversized: Boolean,
    val exceedsMaxLimit: Boolean,
    val estimatedCostUsd: Double,
)

data class CutdownAnalysis(
    val trimMm: Double,
    val originalDimensions: ParcelDimensionsMm,
    val trimmedDimensions: ParcelDimensionsMm,
    val originalVolumeIn3: Double,
    val trimmedVolumeIn3: Double,
    val volumeReductionPct: Double,
    val originalBestQuote: CarrierQuote,
    val trimmedBestQuote: CarrierQuote,
    val savedBillableLb: Int,
    val estimatedSavingsUsd: Double,
)

@Serializable
data class NormalizedPoint(
    val x: Float,
    val y: Float,
)

data class HomographyCalibrationResult(
    val matrix: DoubleArray?,
    val isValid: Boolean,
    val parcelLengthMm: Double,
    val parcelWidthMm: Double,
    val geometryErrorPct: Double,
    val statusReason: String,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is HomographyCalibrationResult) return false
        return isValid == other.isValid &&
            parcelLengthMm == other.parcelLengthMm &&
            parcelWidthMm == other.parcelWidthMm &&
            geometryErrorPct == other.geometryErrorPct &&
            statusReason == other.statusReason &&
            (matrix contentEquals other.matrix)
    }

    override fun hashCode(): Int {
        var result = matrix?.contentHashCode() ?: 0
        result = 31 * result + isValid.hashCode()
        result = 31 * result + parcelLengthMm.hashCode()
        result = 31 * result + parcelWidthMm.hashCode()
        result = 31 * result + geometryErrorPct.hashCode()
        result = 31 * result + statusReason.hashCode()
        return result
    }
}

@Serializable
data class ParcelMeasurementRecord(
    val id: String,
    val label: String,
    val lengthMm: Double,
    val widthMm: Double,
    val heightMm: Double,
    val actualWeightGrams: Double,
    val bestCarrierName: String,
    val billableWeightLb: Int,
    val estimatedSavingsUsd: Double,
    val calibrationSource: String,
    val createdAtEpochMs: Long,
) {
    fun toDimensions(): ParcelDimensionsMm = ParcelDimensionsMm(
        lengthMm = lengthMm,
        widthMm = widthMm,
        heightMm = heightMm,
        actualWeightGrams = actualWeightGrams,
    )
}

@Serializable
data class BoxPresetRecord(
    val id: String,
    val skuCode: String,
    val name: String,
    val lengthMm: Double,
    val widthMm: Double,
    val heightMm: Double,
    val tareWeightGrams: Double,
    val unitCostUsd: Double,
)

@Serializable
data class AiPackRecommendation(
    val recommendedBoxName: String,
    val boxLengthIn: Double,
    val boxWidthIn: Double,
    val boxHeightIn: Double,
    val voidFillMarginMm: Int,
    val protectionGrade: String,
    val bestCarrier: String,
    val estimatedDimWeightLb: Int,
    val reasoning: String,
    val isOfflineHeuristic: Boolean = false,
)

data class BatchParcelSummary(
    val carrierName: String,
    val totalBillableLb: Int,
    val oversizedParcelCount: Int,
    val totalEstimatedCostUsd: Double,
)
