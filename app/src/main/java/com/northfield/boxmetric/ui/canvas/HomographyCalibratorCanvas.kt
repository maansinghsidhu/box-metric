package com.northfield.boxmetric.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.boxmetric.domain.model.NormalizedPoint
import com.northfield.boxmetric.ui.theme.BrandCaliperTeal
import com.northfield.boxmetric.ui.theme.BrandReticleInk
import com.northfield.boxmetric.ui.theme.BrandSafetyOrange
import com.northfield.boxmetric.ui.theme.DarkOnSurface
import com.northfield.boxmetric.ui.theme.JetBrainsMonoFamily
import kotlin.math.hypot

@Composable
fun HomographyCalibratorCanvas(
    cardCorners: List<NormalizedPoint>,
    parcelCorners: List<NormalizedPoint>,
    parcelLengthLabel: String,
    parcelWidthLabel: String,
    isGeometryValid: Boolean,
    showEngineeringGrid: Boolean,
    onCardCornerMoved: (index: Int, point: NormalizedPoint) -> Unit,
    onParcelCornerMoved: (index: Int, point: NormalizedPoint) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    val currentCardCorners by rememberUpdatedState(cardCorners)
    val currentParcelCorners by rememberUpdatedState(parcelCorners)

    // 0..3 = card corners, 4..7 = parcel corners, -1 = none
    var activeHandle by remember { mutableIntStateOf(-1) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "4-corner planar homography card and parcel calibrator"
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val touchThresholdPx = 44.dp.toPx()

                        var bestIdx = -1
                        var bestDist = touchThresholdPx

                        currentCardCorners.forEachIndexed { idx, pt ->
                            val d = hypot(pt.x * w - startOffset.x, pt.y * h - startOffset.y)
                            if (d < bestDist) {
                                bestDist = d
                                bestIdx = idx
                            }
                        }
                        currentParcelCorners.forEachIndexed { idx, pt ->
                            val d = hypot(pt.x * w - startOffset.x, pt.y * h - startOffset.y)
                            if (d < bestDist) {
                                bestDist = d
                                bestIdx = 4 + idx
                            }
                        }
                        activeHandle = bestIdx
                        if (bestIdx >= 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    onDragEnd = { activeHandle = -1 },
                    onDragCancel = { activeHandle = -1 },
                    onDrag = { change, dragAmount ->
                        if (activeHandle < 0) return@detectDragGestures
                        change.consume()
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val dx = dragAmount.x / w
                        val dy = dragAmount.y / h

                        if (activeHandle in 0..3) {
                            val pt = currentCardCorners.getOrNull(activeHandle) ?: return@detectDragGestures
                            val updated = NormalizedPoint(
                                x = (pt.x + dx).coerceIn(0.04f, 0.96f),
                                y = (pt.y + dy).coerceIn(0.06f, 0.94f),
                            )
                            onCardCornerMoved(activeHandle, updated)
                        } else if (activeHandle in 4..7) {
                            val pIdx = activeHandle - 4
                            val pt = currentParcelCorners.getOrNull(pIdx) ?: return@detectDragGestures
                            val updated = NormalizedPoint(
                                x = (pt.x + dx).coerceIn(0.04f, 0.96f),
                                y = (pt.y + dy).coerceIn(0.06f, 0.94f),
                            )
                            onParcelCornerMoved(pIdx, updated)
                        }
                    },
                )
            },
    ) {
        val w = size.width
        val h = size.height

        if (showEngineeringGrid) {
            val step = 32.dp.toPx()
            val gridColor = DarkOnSurface.copy(alpha = 0.08f)
            var x = step
            while (x < w) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = step
            while (y < h) {
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }
        }

        val cardColor = if (isGeometryValid) BrandSafetyOrange else androidx.compose.ui.graphics.Color(0xFFEF4444)
        val parcelPts = parcelCorners.map { Offset(it.x * w, it.y * h) }
        val cardPts = cardCorners.map { Offset(it.x * w, it.y * h) }

        if (parcelPts.size == 4) {
            val parcelPath = Path().apply {
                moveTo(parcelPts[0].x, parcelPts[0].y)
                lineTo(parcelPts[1].x, parcelPts[1].y)
                lineTo(parcelPts[2].x, parcelPts[2].y)
                lineTo(parcelPts[3].x, parcelPts[3].y)
                close()
            }
            drawPath(parcelPath, color = BrandCaliperTeal.copy(alpha = 0.16f))
            drawPath(
                parcelPath,
                color = BrandCaliperTeal,
                style = Stroke(width = 3.dp.toPx()),
            )
            // Diagonal caliper sightline
            drawLine(
                color = BrandCaliperTeal.copy(alpha = 0.65f),
                start = parcelPts[0],
                end = parcelPts[2],
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
            )

            // Edge labels
            val topMid = Offset((parcelPts[0].x + parcelPts[1].x) / 2f, (parcelPts[0].y + parcelPts[1].y) / 2f)
            val rightMid = Offset((parcelPts[1].x + parcelPts[2].x) / 2f, (parcelPts[1].y + parcelPts[2].y) / 2f)

            val lengthMeasure = textMeasurer.measure(
                text = parcelLengthLabel,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = DarkOnSurface,
                ),
            )
            drawText(
                textLayoutResult = lengthMeasure,
                topLeft = Offset(
                    (topMid.x - lengthMeasure.size.width / 2f).coerceIn(8f, w - lengthMeasure.size.width - 8f),
                    (topMid.y - lengthMeasure.size.height - 8f).coerceAtLeast(8f),
                ),
            )

            val widthMeasure = textMeasurer.measure(
                text = parcelWidthLabel,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = DarkOnSurface,
                ),
            )
            drawText(
                textLayoutResult = widthMeasure,
                topLeft = Offset(
                    (rightMid.x - widthMeasure.size.width - 10f).coerceAtLeast(8f),
                    (rightMid.y - widthMeasure.size.height / 2f).coerceIn(8f, h - widthMeasure.size.height - 8f),
                ),
            )

            parcelPts.forEachIndexed { idx, pt ->
                val isSelected = activeHandle == 4 + idx
                drawCircle(
                    color = BrandReticleInk,
                    radius = if (isSelected) 12.dp.toPx() else 9.dp.toPx(),
                    center = pt,
                )
                drawCircle(
                    color = BrandCaliperTeal,
                    radius = if (isSelected) 9.dp.toPx() else 6.5.dp.toPx(),
                    center = pt,
                )
            }
        }

        if (cardPts.size == 4) {
            val cardPath = Path().apply {
                moveTo(cardPts[0].x, cardPts[0].y)
                lineTo(cardPts[1].x, cardPts[1].y)
                lineTo(cardPts[2].x, cardPts[2].y)
                lineTo(cardPts[3].x, cardPts[3].y)
                close()
            }
            drawPath(cardPath, color = cardColor.copy(alpha = 0.20f))
            drawPath(
                cardPath,
                color = cardColor,
                style = Stroke(width = 2.8.dp.toPx()),
            )
            val cardLabel = textMeasurer.measure(
                text = "ID-1 CARD 85.6×54.0",
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = cardColor,
                ),
            )
            drawText(
                textLayoutResult = cardLabel,
                topLeft = Offset(
                    cardPts[0].x.coerceIn(8f, (w - cardLabel.size.width - 8f).coerceAtLeast(8f)),
                    (cardPts[3].y + 8f).coerceAtMost(h - cardLabel.size.height - 8f),
                ),
            )
            cardPts.forEachIndexed { idx, pt ->
                val isSelected = activeHandle == idx
                drawCircle(
                    color = BrandReticleInk,
                    radius = if (isSelected) 12.dp.toPx() else 8.5.dp.toPx(),
                    center = pt,
                )
                drawCircle(
                    color = cardColor,
                    radius = if (isSelected) 9.dp.toPx() else 6.dp.toPx(),
                    center = pt,
                )
            }
        }
    }
}
