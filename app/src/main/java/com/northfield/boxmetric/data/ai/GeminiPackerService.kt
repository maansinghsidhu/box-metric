package com.northfield.boxmetric.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.boxmetric.domain.model.AiPackRecommendation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.math.max

class GeminiPackerService(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun recommendPackaging(
        itemNotes: String,
        isFragile: Boolean,
        photoBitmap: Bitmap?,
    ): AiPackRecommendation = withContext(Dispatchers.IO) {
        val firebaseInitialized = runCatching {
            FirebaseApp.getApps(appContext).isNotEmpty()
        }.getOrDefault(false)

        if (!firebaseInitialized) {
            return@withContext buildDeterministicFallback(
                itemNotes = itemNotes,
                isFragile = isFragile,
                reasonPrefix = "Offline Heuristic Preview (cloud AI inactive in local/CI mode): ",
            )
        }

        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel(modelName = "gemini-2.5-flash")

            val promptText = buildString {
                append("Analyze these parcel items for optimal shipping box selection. ")
                append("Items description: \"${itemNotes.ifBlank { "Loose tabletop retail items" }}\". ")
                append("Fragile flag: $isFragile. ")
                append("Return ONLY valid JSON with exact fields: ")
                append("{\"recommendedBoxName\":String,\"boxLengthIn\":Double,\"boxWidthIn\":Double,")
                append("\"boxHeightIn\":Double,\"voidFillMarginMm\":Int,\"protectionGrade\":String,")
                append("\"bestCarrier\":String,\"estimatedDimWeightLb\":Int,\"reasoning\":String}")
            }

            val response = model.generateContent(
                content {
                    if (photoBitmap != null) {
                        image(photoBitmap)
                    }
                    text(promptText)
                },
            )
            val raw = response.text.orEmpty()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            json.decodeFromString<AiPackRecommendation>(raw).copy(isOfflineHeuristic = false)
        }.getOrElse {
            buildDeterministicFallback(
                itemNotes = itemNotes,
                isFragile = isFragile,
                reasonPrefix = "Offline Heuristic Fallback (network unavailable): ",
            )
        }
    }

    companion object {
        fun buildDeterministicFallback(
            itemNotes: String,
            isFragile: Boolean,
            reasonPrefix: String = "Offline Heuristic Preview: ",
        ): AiPackRecommendation {
            val lower = itemNotes.lowercase()
            return when {
                lower.contains("mug") || lower.contains("glass") || lower.contains("ceramic") || isFragile -> {
                    val margin = if (isFragile) 38 else 25
                    AiPackRecommendation(
                        recommendedBoxName = "10 × 8 × 6\" Double-Wall Corrugated",
                        boxLengthIn = 10.0,
                        boxWidthIn = 8.0,
                        boxHeightIn = 6.0,
                        voidFillMarginMm = margin,
                        protectionGrade = "32 ECT Double-Wall + Bubble Wrap",
                        bestCarrier = "USPS Ground/Priority",
                        estimatedDimWeightLb = 3,
                        reasoning = "${reasonPrefix}Sized with ${margin}mm perimeter cushion to prevent " +
                            "corner crush while staying at 3 lb USPS dim tier (480 in³ / 166).",
                        isOfflineHeuristic = true,
                    )
                }
                lower.contains("apparel") ||
                    lower.contains("shirt") ||
                    lower.contains("hoodie") ||
                    lower.contains("soft") -> {
                    AiPackRecommendation(
                        recommendedBoxName = "12 × 9 × 2\" Gusseted Poly Mailer",
                        boxLengthIn = 12.0,
                        boxWidthIn = 9.0,
                        boxHeightIn = 2.0,
                        voidFillMarginMm = 10,
                        protectionGrade = "2.5 mil Tear-Proof Poly",
                        bestCarrier = "USPS Ground/Priority",
                        estimatedDimWeightLb = 2,
                        reasoning = "${reasonPrefix}Soft goods eliminate rigid corner voids; " +
                            "2\" compressed height keeps cubic volume at 216 in³ (2 lb dim).",
                        isOfflineHeuristic = true,
                    )
                }
                else -> {
                    val extraH = if (itemNotes.length > 40) 6.0 else 4.0
                    val dimLb = max(2, ((12.0 * 9.0 * extraH) / 166.0).toInt() + 1)
                    AiPackRecommendation(
                        recommendedBoxName = "12 × 9 × ${extraH.toInt()}\" RSC Kraft Mailer",
                        boxLengthIn = 12.0,
                        boxWidthIn = 9.0,
                        boxHeightIn = extraH,
                        voidFillMarginMm = 19,
                        protectionGrade = "32 ECT Single-Wall + Kraft Paper",
                        bestCarrier = "USPS Ground/Priority",
                        estimatedDimWeightLb = dimLb,
                        reasoning = "${reasonPrefix}Balanced 12×9\" footprint with 19mm kraft fill " +
                            "minimizes dead air and avoids UPS/FedEx 139 divisor surcharge.",
                        isOfflineHeuristic = true,
                    )
                }
            }
        }
    }
}
