package com.northfield.boxmetric.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.boxmetric.domain.model.ParcelDimensionsMm
import com.northfield.boxmetric.ui.theme.BrandCaliperTeal
import com.northfield.boxmetric.ui.theme.BrandSafetyOrange
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private data class Vec3(val x: Double, val y: Double, val z: Double)

private data class BoxRenderSpec(
    val halfL: Double,
    val halfW: Double,
    val fullH: Double,
    val trimmedH: Double,
    val trimMm: Double,
    val unfold: Double,
    val project: (Vec3) -> Offset,
    val isDarkSurface: Boolean,
)

private data class QuadCorners(
    val a: Offset,
    val b: Offset,
    val c: Offset,
    val d: Offset,
)

@Composable
fun IsometricBoxUnfoldCanvas(
    dimensions: ParcelDimensionsMm,
    trimMm: Double,
    unfoldProgress: Float,
    isDarkSurface: Boolean,
    modifier: Modifier = Modifier,
) {
    var yawDeg by rememberSaveable { mutableFloatStateOf(36f) }
    var pitchDeg by rememberSaveable { mutableFloatStateOf(26f) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .semantics {
                contentDescription = "Interactive 3D isometric box unfold and height-trim preview"
            }
            .pointerInput(Unit) {
                detectDragGestures { change, drag ->
                    change.consume()
                    yawDeg = (yawDeg + drag.x * 0.45f).coerceIn(-75f, 75f)
                    pitchDeg = (pitchDeg + drag.y * 0.35f).coerceIn(10f, 65f)
                }
            },
    ) {
        val maxSpan = max(dimensions.lengthMm, max(dimensions.widthMm, dimensions.heightMm)).coerceAtLeast(50.0)
        val scale = (minOf(size.width, size.height) * 0.46) / maxSpan
        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val center = Offset(size.width * 0.5f, size.height * 0.62f)

        val spec = BoxRenderSpec(
            halfL = dimensions.lengthMm * 0.5 * scale,
            halfW = dimensions.widthMm * 0.5 * scale,
            fullH = dimensions.heightMm * scale,
            trimmedH = (dimensions.heightMm - trimMm).coerceAtLeast(10.0) * scale,
            trimMm = trimMm,
            unfold = unfoldProgress.toDouble(),
            project = { p ->
                val rx = p.x * cos(yawRad) - p.z * sin(yawRad)
                val rz = p.x * sin(yawRad) + p.z * cos(yawRad)
                val ry = p.y * cos(pitchRad) - rz * sin(pitchRad)
                Offset(center.x + rx.toFloat(), center.y - ry.toFloat())
            },
            isDarkSurface = isDarkSurface,
        )

        if (unfoldProgress > 0.08f) {
            drawUnfoldedDieline(spec)
        } else {
            drawClosedIsometricBox(spec)
        }
    }
}

private fun DrawScope.drawClosedIsometricBox(spec: BoxRenderSpec) {
    val edgeColor = if (spec.isDarkSurface) Color(0xFFECE7DF) else Color(0xFF181C20)
    val kraftTop = if (spec.isDarkSurface) Color(0xFF333D4B) else Color(0xFFD8C2A2)
    val kraftFront = if (spec.isDarkSurface) Color(0xFF28303C) else Color(0xFFCBB18B)
    val kraftSide = if (spec.isDarkSurface) Color(0xFF212832) else Color(0xFFB99D75)

    val p = spec.project
    val b0 = p(Vec3(-spec.halfL, 0.0, -spec.halfW))
    val b1 = p(Vec3(spec.halfL, 0.0, -spec.halfW))
    val b2 = p(Vec3(spec.halfL, 0.0, spec.halfW))
    val b3 = p(Vec3(-spec.halfL, 0.0, spec.halfW))

    val m0 = p(Vec3(-spec.halfL, spec.trimmedH, -spec.halfW))
    val m1 = p(Vec3(spec.halfL, spec.trimmedH, -spec.halfW))
    val m2 = p(Vec3(spec.halfL, spec.trimmedH, spec.halfW))
    val m3 = p(Vec3(-spec.halfL, spec.trimmedH, spec.halfW))

    drawQuad(QuadCorners(b0, b1, b2, b3), Color.Black.copy(alpha = 0.14f))
    drawQuad(QuadCorners(b3, b2, m2, m3), kraftFront)
    drawQuad(QuadCorners(b2, b1, m1, m2), kraftSide)
    drawQuad(QuadCorners(m0, m1, m2, m3), kraftTop)

    val stroke = Stroke(width = 2.dp.toPx())
    drawQuadStroke(QuadCorners(b3, b2, m2, m3), edgeColor, stroke)
    drawQuadStroke(QuadCorners(b2, b1, m1, m2), edgeColor, stroke)
    drawQuadStroke(QuadCorners(m0, m1, m2, m3), edgeColor, stroke)

    val seamStart = Offset((m0.x + m3.x) * 0.5f, (m0.y + m3.y) * 0.5f)
    val seamEnd = Offset((m1.x + m2.x) * 0.5f, (m1.y + m2.y) * 0.5f)
    drawLine(color = BrandCaliperTeal, start = seamStart, end = seamEnd, strokeWidth = 3.dp.toPx())

    if (spec.trimMm > 1.0) {
        drawTrimCrown(spec, QuadCorners(m0, m1, m2, m3))
    }
}

private fun DrawScope.drawTrimCrown(spec: BoxRenderSpec, midTop: QuadCorners) {
    val p = spec.project
    val t0 = p(Vec3(-spec.halfL, spec.fullH, -spec.halfW))
    val t1 = p(Vec3(spec.halfL, spec.fullH, -spec.halfW))
    val t2 = p(Vec3(spec.halfL, spec.fullH, spec.halfW))
    val t3 = p(Vec3(-spec.halfL, spec.fullH, spec.halfW))

    drawQuad(QuadCorners(midTop.d, midTop.c, t2, t3), BrandSafetyOrange.copy(alpha = 0.18f))
    drawQuad(QuadCorners(midTop.c, midTop.b, t1, t2), BrandSafetyOrange.copy(alpha = 0.18f))
    drawQuad(QuadCorners(t0, t1, t2, t3), BrandSafetyOrange.copy(alpha = 0.10f))

    val dashed = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    drawQuadStroke(QuadCorners(t0, t1, t2, t3), BrandSafetyOrange.copy(alpha = 0.7f), dashed)
    drawLine(BrandSafetyOrange, midTop.d, t3, strokeWidth = 1.5.dp.toPx())
    drawLine(BrandSafetyOrange, midTop.c, t2, strokeWidth = 1.5.dp.toPx())
    drawLine(BrandSafetyOrange, midTop.b, t1, strokeWidth = 1.5.dp.toPx())
    drawLine(BrandSafetyOrange, midTop.d, midTop.c, strokeWidth = 3.dp.toPx())
    drawLine(BrandSafetyOrange, midTop.c, midTop.b, strokeWidth = 3.dp.toPx())
}

private fun DrawScope.drawUnfoldedDieline(spec: BoxRenderSpec) {
    val edgeColor = if (spec.isDarkSurface) Color(0xFFECE7DF) else Color(0xFF181C20)
    val faceColor = if (spec.isDarkSurface) Color(0xFF28303C) else Color(0xFFCBB18B)
    val angle = spec.unfold * (Math.PI / 2.0)
    val cosA = cos(angle)
    val sinA = sin(angle)

    val p = spec.project
    val base = QuadCorners(
        p(Vec3(-spec.halfL, 0.0, -spec.halfW)),
        p(Vec3(spec.halfL, 0.0, -spec.halfW)),
        p(Vec3(spec.halfL, 0.0, spec.halfW)),
        p(Vec3(-spec.halfL, 0.0, spec.halfW)),
    )
    drawQuad(base, faceColor.copy(alpha = 0.9f))
    drawQuadStroke(base, BrandCaliperTeal, Stroke(width = 2.5.dp.toPx()))

    val wallDirs = listOf(
        Triple(Vec3(-spec.halfL, 0.0, spec.halfW), Vec3(spec.halfL, 0.0, spec.halfW), 0.0 to 1.0),
        Triple(Vec3(-spec.halfL, 0.0, -spec.halfW), Vec3(spec.halfL, 0.0, -spec.halfW), 0.0 to -1.0),
        Triple(Vec3(-spec.halfL, 0.0, -spec.halfW), Vec3(-spec.halfL, 0.0, spec.halfW), -1.0 to 0.0),
        Triple(Vec3(spec.halfL, 0.0, -spec.halfW), Vec3(spec.halfL, 0.0, spec.halfW), 1.0 to 0.0),
    )
    wallDirs.forEach { (pA, pB, outVec) ->
        val (outX, outZ) = outVec
        val quad = QuadCorners(
            p(pA),
            p(pB),
            p(Vec3(pB.x + outX * spec.fullH * sinA, spec.fullH * cosA, pB.z + outZ * spec.fullH * sinA)),
            p(Vec3(pA.x + outX * spec.fullH * sinA, spec.fullH * cosA, pA.z + outZ * spec.fullH * sinA)),
        )
        drawQuad(quad, faceColor.copy(alpha = 0.65f))
        drawQuadStroke(quad, edgeColor, Stroke(width = 1.8.dp.toPx()))
        if (spec.trimmedH < spec.fullH - 1.0) {
            val s1 = p(
                Vec3(pA.x + outX * spec.trimmedH * sinA, spec.trimmedH * cosA, pA.z + outZ * spec.trimmedH * sinA),
            )
            val s2 = p(
                Vec3(pB.x + outX * spec.trimmedH * sinA, spec.trimmedH * cosA, pB.z + outZ * spec.trimmedH * sinA),
            )
            drawLine(
                color = BrandSafetyOrange,
                start = s1,
                end = s2,
                strokeWidth = 2.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            )
        }
    }
}

private fun DrawScope.drawQuad(quad: QuadCorners, color: Color) {
    val path = Path().apply {
        moveTo(quad.a.x, quad.a.y)
        lineTo(quad.b.x, quad.b.y)
        lineTo(quad.c.x, quad.c.y)
        lineTo(quad.d.x, quad.d.y)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawQuadStroke(quad: QuadCorners, color: Color, stroke: Stroke) {
    val path = Path().apply {
        moveTo(quad.a.x, quad.a.y)
        lineTo(quad.b.x, quad.b.y)
        lineTo(quad.c.x, quad.c.y)
        lineTo(quad.d.x, quad.d.y)
        close()
    }
    drawPath(path, color = color, style = stroke)
}
