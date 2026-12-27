package com.northfield.boxmetric.domain.export

import com.northfield.boxmetric.domain.model.BoxPresetRecord
import com.northfield.boxmetric.domain.model.CarrierDivisorProfile
import com.northfield.boxmetric.domain.model.CarrierQuote
import com.northfield.boxmetric.domain.model.ParcelDimensionsMm
import com.northfield.boxmetric.domain.model.ParcelMeasurementRecord
import com.northfield.boxmetric.domain.model.UnitSystem
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class ParcelBackupBundle(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val measurements: List<ParcelMeasurementRecord>,
    val presets: List<BoxPresetRecord>,
    val customDivisors: List<CarrierDivisorProfile>,
)

object ParcelExportCodec {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024 // 2 MB cap
    const val MAX_IMPORT_RECORDS = 500

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Escapes formula-injection prefixes (=, +, -, @, \t, \r) and wraps in RFC-4180 CSV quotes cleanly.
     */
    fun sanitizeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart(' ')
        val isFormula = trimmedStart.isNotEmpty() &&
            trimmedStart[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')
        val safe = if (isFormula) "'$raw" else raw
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun formatSingleQuoteText(
        label: String,
        dimensions: ParcelDimensionsMm,
        quotes: List<CarrierQuote>,
        unitSystem: UnitSystem,
    ): String {
        val dimText = if (unitSystem == UnitSystem.IMPERIAL_IN_LB) {
            String.format(
                Locale.US,
                "%.2f × %.2f × %.2f in (%.1f in³, L+G %.1f in, %.1f lb actual)",
                dimensions.lengthIn,
                dimensions.widthIn,
                dimensions.heightIn,
                dimensions.cubicInches,
                dimensions.lengthPlusGirthIn,
                dimensions.actualWeightLb,
            )
        } else {
            String.format(
                Locale.US,
                "%.1f × %.1f × %.1f cm (%.2f L, L+G %.1f cm, %.2f kg actual)",
                dimensions.lengthCm,
                dimensions.widthCm,
                dimensions.heightCm,
                dimensions.liters,
                dimensions.lengthPlusGirthCm,
                dimensions.actualWeightKg,
            )
        }

        val lines = buildString {
            appendLine("BoxMetric Parcel Spec — $label")
            appendLine("Dimensions: $dimText")
            appendLine("Carrier Dim-Weight Comparison:")
            quotes.forEach { q ->
                appendLine(
                    String.format(
                        Locale.US,
                        "- %s: %d lb billable (dim %.1f lb) · Est $%.2f%s",
                        q.profile.name,
                        q.billableWeightLb,
                        q.dimWeightLb,
                        q.estimatedCostUsd,
                        if (q.isOversized) " [OVERSIZED]" else "",
                    ),
                )
            }
        }
        return lines.trimEnd()
    }

    fun toCsv(records: List<ParcelMeasurementRecord>): String {
        val header = listOf(
            "ID",
            "Label",
            "Length_in",
            "Width_in",
            "Height_in",
            "Length_cm",
            "Width_cm",
            "Height_cm",
            "Best_Carrier",
            "Billable_lb",
            "Cutdown_Savings_USD",
            "Source",
        ).joinToString(",") { sanitizeCsvCell(it) }

        val rows = records.take(MAX_IMPORT_RECORDS).map { rec ->
            val d = rec.toDimensions()
            listOf(
                rec.id,
                rec.label,
                String.format(Locale.US, "%.2f", d.lengthIn),
                String.format(Locale.US, "%.2f", d.widthIn),
                String.format(Locale.US, "%.2f", d.heightIn),
                String.format(Locale.US, "%.1f", d.lengthCm),
                String.format(Locale.US, "%.1f", d.widthCm),
                String.format(Locale.US, "%.1f", d.heightCm),
                rec.bestCarrierName,
                rec.billableWeightLb.toString(),
                String.format(Locale.US, "%.2f", rec.estimatedSavingsUsd),
                rec.calibrationSource,
            ).joinToString(",") { sanitizeCsvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun encodeBundleJson(bundle: ParcelBackupBundle): String {
        val bounded = bundle.copy(
            measurements = bundle.measurements.take(MAX_IMPORT_RECORDS),
            presets = bundle.presets.take(MAX_IMPORT_RECORDS),
            customDivisors = bundle.customDivisors.take(50),
        )
        return json.encodeToString(bounded)
    }

    fun decodeBundleJson(rawJson: String): Result<ParcelBackupBundle> {
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import file exceeds 2 MB safety limit"))
        }
        return runCatching {
            val parsed = json.decodeFromString<ParcelBackupBundle>(rawJson)
            require(parsed.measurements.size <= MAX_IMPORT_RECORDS) {
                "Measurements exceed $MAX_IMPORT_RECORDS item limit"
            }
            require(parsed.presets.size <= MAX_IMPORT_RECORDS) {
                "Presets exceed $MAX_IMPORT_RECORDS item limit"
            }
            parsed.copy(
                measurements = parsed.measurements.map { m ->
                    val safeDims = m.toDimensions().sanitized()
                    m.copy(
                        label = m.label.take(80).ifBlank { "Parcel" },
                        lengthMm = safeDims.lengthMm,
                        widthMm = safeDims.widthMm,
                        heightMm = safeDims.heightMm,
                        actualWeightGrams = safeDims.actualWeightGrams,
                    )
                },
                presets = parsed.presets.map { p ->
                    p.copy(
                        skuCode = p.skuCode.take(32),
                        name = p.name.take(80).ifBlank { "Box Preset" },
                        lengthMm = p.lengthMm.coerceIn(10.0, 3000.0),
                        widthMm = p.widthMm.coerceIn(10.0, 3000.0),
                        heightMm = p.heightMm.coerceIn(10.0, 3000.0),
                    )
                },
                customDivisors = parsed.customDivisors.take(50).map { c ->
                    c.copy(
                        name = c.name.take(64).ifBlank { "Custom Carrier" },
                        divisorImperial = c.divisorImperial.coerceIn(50.0, 400.0),
                        divisorMetric = c.divisorMetric.coerceIn(1000.0, 12000.0),
                        isCustom = true,
                    )
                },
            )
        }
    }
}
