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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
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
    var activeHandle by remember { mutableIntStateOf(-1) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = "4-corner planar homography card and parcel calibrator" }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        val picked = pickNearestCornerHandle(
                            startOffset = startOffset,
                            dragState = CalibratorDragState(
                                widthPx = size.width.toFloat().coerceAtLeast(1f),
                                heightPx = size.height.toFloat().coerceAtLeast(1f),
                                touchRadiusPx = 44.dp.toPx(),
                                cardCorners = currentCardCorners,
                                parcelCorners = currentParcelCorners,
                            ),
                        )
                        activeHandle = picked
                        if (picked >= 0) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onDragEnd = { activeHandle = -1 },
                    onDragCancel = { activeHandle = -1 },
                    onDrag = { change, dragAmount ->
                        if (activeHandle < 0) return@detectDragGestures
                        change.consume()
                        applyCornerDrag(
                            handleIndex = activeHandle,
                            dragAmount = dragAmount,
                            dragState = CalibratorDragState(
                                widthPx = size.width.toFloat().coerceAtLeast(1f),
                                heightPx = size.height.toFloat().coerceAtLeast(1f),
                                touchRadiusPx = 0f,
                                cardCorners = currentCardCorners,
                                parcelCorners = currentParcelCorners,
                            ),
                            onCardMoved = onCardCornerMoved,
                            onParcelMoved = onParcelCornerMoved,
                        )
                    },
                )
            },
    ) {
        if (showEngineeringGrid) {
            drawCalibratorGrid()
        }
        val cardColor = if (isGeometryValid) BrandSafetyOrange else Color(0xFFEF4444)
        drawParcelCalibratorOverlay(
            parcelCorners = parcelCorners,
            lengthLabel = parcelLengthLabel,
            widthLabel = parcelWidthLabel,
            activeHandle = activeHandle,
            textMeasurer = textMeasurer,
        )
        drawCardCalibratorOverlay(
            cardCorners = cardCorners,
            cardColor = cardColor,
            activeHandle = activeHandle,
            textMeasurer = textMeasurer,
        )
    }
}

private data class CalibratorDragState(
    val widthPx: Float,
    val heightPx: Float,
    val touchRadiusPx: Float,
    val cardCorners: List<NormalizedPoint>,
    val parcelCorners: List<NormalizedPoint>,
)

private fun pickNearestCornerHandle(
    startOffset: Offset,
    dragState: CalibratorDragState,
): Int {
    var bestIdx = -1
    var bestDist = dragState.touchRadiusPx
    dragState.cardCorners.forEachIndexed { idx, pt ->
        val d = hypot(pt.x * dragState.widthPx - startOffset.x, pt.y * dragState.heightPx - startOffset.y)
        if (d < bestDist) {
            bestDist = d
            bestIdx = idx
        }
    }
    dragState.parcelCorners.forEachIndexed { idx, pt ->
        val d = hypot(pt.x * dragState.widthPx - startOffset.x, pt.y * dragState.heightPx - startOffset.y)
        if (d < bestDist) {
            bestDist = d
            bestIdx = 4 + idx
        }
    }
    return bestIdx
}

private fun applyCornerDrag(
    handleIndex: Int,
    dragAmount: Offset,
    dragState: CalibratorDragState,
    onCardMoved: (Int, NormalizedPoint) -> Unit,
    onParcelMoved: (Int, NormalizedPoint) -> Unit,
) {
    val dx = dragAmount.x / dragState.widthPx
    val dy = dragAmount.y / dragState.heightPx
    if (handleIndex in 0..3) {
        val pt = dragState.cardCorners.getOrNull(handleIndex) ?: return
        onCardMoved(handleIndex, clampedPoint(pt, dx, dy))
    } else if (handleIndex in 4..7) {
        val idx = handleIndex - 4
        val pt = dragState.parcelCorners.getOrNull(idx) ?: return
        onParcelMoved(idx, clampedPoint(pt, dx, dy))
    }
}

private fun clampedPoint(pt: NormalizedPoint, dx: Float, dy: Float): NormalizedPoint {
    return NormalizedPoint(
        x = (pt.x + dx).coerceIn(0.04f, 0.96f),
        y = (pt.y + dy).coerceIn(0.06f, 0.94f),
    )
}

private fun DrawScope.drawCalibratorGrid() {
    val step = 32.dp.toPx()
    val gridColor = DarkOnSurface.copy(alpha = 0.08f)
    var x = step
    while (x < size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = step
    while (y < size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

private fun DrawScope.drawParcelCalibratorOverlay(
    parcelCorners: List<NormalizedPoint>,
    lengthLabel: String,
    widthLabel: String,
    activeHandle: Int,
    textMeasurer: TextMeasurer,
) {
    val pts = parcelCorners.map { Offset(it.x * size.width, it.y * size.height) }
    if (pts.size != 4) return

    val path = quadPath(pts)
    drawPath(path, color = BrandCaliperTeal.copy(alpha = 0.16f))
    drawPath(path, color = BrandCaliperTeal, style = Stroke(width = 3.dp.toPx()))
    drawLine(
        color = BrandCaliperTeal.copy(alpha = 0.65f),
        start = pts[0],
        end = pts[2],
        strokeWidth = 1.5.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
    )

    val labelStyle = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = DarkOnSurface,
    )
    val topMid = Offset((pts[0].x + pts[1].x) / 2f, (pts[0].y + pts[1].y) / 2f)
    val lengthLayout = textMeasurer.measure(text = lengthLabel, style = labelStyle)
    drawText(
        textLayoutResult = lengthLayout,
        topLeft = Offset(
            (topMid.x - lengthLayout.size.width / 2f).coerceIn(8f, size.width - lengthLayout.size.width - 8f),
            (topMid.y - lengthLayout.size.height - 8f).coerceAtLeast(8f),
        ),
    )

    val rightMid = Offset((pts[1].x + pts[2].x) / 2f, (pts[1].y + pts[2].y) / 2f)
    val widthLayout = textMeasurer.measure(text = widthLabel, style = labelStyle)
    drawText(
        textLayoutResult = widthLayout,
        topLeft = Offset(
            (rightMid.x - widthLayout.size.width - 10f).coerceAtLeast(8f),
            (rightMid.y - widthLayout.size.height / 2f).coerceIn(8f, size.height - widthLayout.size.height - 8f),
        ),
    )
    drawCornerHandles(pts = pts, color = BrandCaliperTeal, selectedIndex = activeHandle - 4)
}

private fun DrawScope.drawCardCalibratorOverlay(
    cardCorners: List<NormalizedPoint>,
    cardColor: Color,
    activeHandle: Int,
    textMeasurer: TextMeasurer,
) {
    val pts = cardCorners.map { Offset(it.x * size.width, it.y * size.height) }
    if (pts.size != 4) return

    val path = quadPath(pts)
    drawPath(path, color = cardColor.copy(alpha = 0.20f))
    drawPath(path, color = cardColor, style = Stroke(width = 2.8.dp.toPx()))

    val label = textMeasurer.measure(
        text = "ID-1 CARD 85.6×54.0",
        style = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = cardColor,
        ),
    )
    drawText(
        textLayoutResult = label,
        topLeft = Offset(
            pts[0].x.coerceIn(8f, (size.width - label.size.width - 8f).coerceAtLeast(8f)),
            (pts[3].y + 8f).coerceAtMost(size.height - label.size.height - 8f),
        ),
    )
    drawCornerHandles(pts = pts, color = cardColor, selectedIndex = activeHandle)
}

private fun DrawScope.drawCornerHandles(
    pts: List<Offset>,
    color: Color,
    selectedIndex: Int,
) {
    pts.forEachIndexed { idx, pt ->
        val isSelected = idx == selectedIndex
        drawCircle(
            color = BrandReticleInk,
            radius = if (isSelected) 12.dp.toPx() else 8.5.dp.toPx(),
            center = pt,
        )
        drawCircle(
            color = color,
            radius = if (isSelected) 9.dp.toPx() else 6.dp.toPx(),
            center = pt,
        )
    }
}

private fun quadPath(pts: List<Offset>): Path = Path().apply {
    moveTo(pts[0].x, pts[0].y)
    lineTo(pts[1].x, pts[1].y)
    lineTo(pts[2].x, pts[2].y)
    lineTo(pts[3].x, pts[3].y)
    close()
}
