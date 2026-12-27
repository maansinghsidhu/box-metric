package com.northfield.boxmetric.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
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

/**
 * Interactive 3D Isometric Box Unfold Preview & Height-Trim Cutdown Visualizer.
 * Supports drag-to-orbit azimuth/elevation and smooth 0..1 unfold interpolation into a flat dieline.
 */
@Composable
fun IsometricBoxUnfoldCanvas(
    dimensions: ParcelDimensionsMm,
    trimMm: Double,
    unfoldProgress: Float,
    isDarkSurface: Boolean,
    modifier: Modifier = Modifier,
) {
    var yawDeg by remember { mutableFloatStateOf(36f) }
    var pitchDeg by remember { mutableFloatStateOf(26f) }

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
        val halfL = dimensions.lengthMm * 0.5 * scale
        val halfW = dimensions.widthMm * 0.5 * scale
        val fullH = dimensions.heightMm * scale
        val trimmedH = (dimensions.heightMm - trimMm).coerceAtLeast(10.0) * scale

        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val center = Offset(size.width * 0.5f, size.height * 0.62f)

        fun project(p: Vec3): Offset {
            val rx = p.x * cos(yawRad) - p.z * sin(yawRad)
            val rz = p.x * sin(yawRad) + p.z * cos(yawRad)
            val ry = p.y * cos(pitchRad) - rz * sin(pitchRad)
            return Offset(
                x = center.x + rx.toFloat(),
                y = center.y - ry.toFloat(),
            )
        }

        val edgeColor = if (isDarkSurface) Color(0xFFECE7DF) else Color(0xFF181C20)
        val kraftTop = if (isDarkSurface) Color(0xFF333D4B) else Color(0xFFD8C2A2)
        val kraftFront = if (isDarkSurface) Color(0xFF28303C) else Color(0xFFCBB18B)
        val kraftSide = if (isDarkSurface) Color(0xFF212832) else Color(0xFFB99D75)

        if (unfoldProgress > 0.08f) {
            drawUnfoldedDieline(
                halfL = halfL,
                halfW = halfW,
                fullH = fullH,
                trimmedH = trimmedH,
                unfold = unfoldProgress.toDouble(),
                project = ::project,
                faceColor = kraftFront,
                edgeColor = edgeColor,
            )
        } else {
            // Closed 3D box (0..trimmedH solid carton, trimmedH..fullH cutdown zone)
            val b0 = project(Vec3(-halfL, 0.0, -halfW))
            val b1 = project(Vec3(halfL, 0.0, -halfW))
            val b2 = project(Vec3(halfL, 0.0, halfW))
            val b3 = project(Vec3(-halfL, 0.0, halfW))

            val m0 = project(Vec3(-halfL, trimmedH, -halfW))
            val m1 = project(Vec3(halfL, trimmedH, -halfW))
            val m2 = project(Vec3(halfL, trimmedH, halfW))
            val m3 = project(Vec3(-halfL, trimmedH, halfW))

            val t0 = project(Vec3(-halfL, fullH, -halfW))
            val t1 = project(Vec3(halfL, fullH, -halfW))
            val t2 = project(Vec3(halfL, fullH, halfW))
            val t3 = project(Vec3(-halfL, fullH, halfW))

            // Base footprint shadow
            drawQuad(b0, b1, b2, b3, Color.Black.copy(alpha = 0.14f))

            // Left/Front & Right faces up to trimmedH
            drawQuad(b3, b2, m2, m3, kraftFront)
            drawQuad(b2, b1, m1, m2, kraftSide)
            drawQuad(m0, m1, m2, m3, kraftTop)

            // Outer structural edges
            val stroke = Stroke(width = 2.dp.toPx())
            drawQuadStroke(b3, b2, m2, m3, edgeColor, stroke)
            drawQuadStroke(b2, b1, m1, m2, edgeColor, stroke)
            drawQuadStroke(m0, m1, m2, m3, edgeColor, stroke)

            // Center tape seam on top face
            val seamStart = Offset((m0.x + m3.x) * 0.5f, (m0.y + m3.y) * 0.5f)
            val seamEnd = Offset((m1.x + m2.x) * 0.5f, (m1.y + m2.y) * 0.5f)
            drawLine(
                color = BrandCaliperTeal,
                start = seamStart,
                end = seamEnd,
                strokeWidth = 3.dp.toPx(),
            )

            // Cutdown trim crown (if trimMm > 1 mm)
            if (trimMm > 1.0) {
                val trimFill = BrandSafetyOrange.copy(alpha = 0.18f)
                drawQuad(m3, m2, t2, t3, trimFill)
                drawQuad(m2, m1, t1, t2, trimFill)
                drawQuad(t0, t1, t2, t3, BrandSafetyOrange.copy(alpha = 0.10f))

                val dashed = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )
                drawQuadStroke(t0, t1, t2, t3, BrandSafetyOrange.copy(alpha = 0.7f), dashed)
                drawLine(BrandSafetyOrange, m3, t3, strokeWidth = 1.5.dp.toPx())
                drawLine(BrandSafetyOrange, m2, t2, strokeWidth = 1.5.dp.toPx())
                drawLine(BrandSafetyOrange, m1, t1, strokeWidth = 1.5.dp.toPx())

                // High-visibility score line at trimmedH
                drawLine(BrandSafetyOrange, m3, m2, strokeWidth = 3.dp.toPx())
                drawLine(BrandSafetyOrange, m2, m1, strokeWidth = 3.dp.toPx())
            }
        }
    }
}

private fun DrawScope.drawUnfoldedDieline(
    halfL: Double,
    halfW: Double,
    fullH: Double,
    trimmedH: Double,
    unfold: Double,
    project: (Vec3) -> Offset,
    faceColor: Color,
    edgeColor: Color,
) {
    val angle = unfold * (Math.PI / 2.0) // 0 = vertical wall, pi/2 = flat on floor
    val cosA = cos(angle)
    val sinA = sin(angle)

    val b0 = project(Vec3(-halfL, 0.0, -halfW))
    val b1 = project(Vec3(halfL, 0.0, -halfW))
    val b2 = project(Vec3(halfL, 0.0, halfW))
    val b3 = project(Vec3(-halfL, 0.0, halfW))

    drawQuad(b0, b1, b2, b3, faceColor.copy(alpha = 0.9f))
    drawQuadStroke(b0, b1, b2, b3, BrandCaliperTeal, Stroke(width = 2.5.dp.toPx()))

    fun drawWall(
        pA: Vec3,
        pB: Vec3,
        outX: Double,
        outZ: Double,
    ) {
        val hLen = fullH
        val dy = hLen * cosA
        val dx = outX * hLen * sinA
        val dz = outZ * hLen * sinA

        val a = project(pA)
        val b = project(pB)
        val c = project(Vec3(pB.x + dx, dy, pB.z + dz))
        val d = project(Vec3(pA.x + dx, dy, pA.z + dz))

        drawQuad(a, b, c, d, faceColor.copy(alpha = 0.65f))
        drawQuadStroke(a, b, c, d, edgeColor, Stroke(width = 1.8.dp.toPx()))

        if (trimmedH < fullH - 1.0) {
            val ty = trimmedH * cosA
            val tx = outX * trimmedH * sinA
            val tz = outZ * trimmedH * sinA
            val s1 = project(Vec3(pA.x + tx, ty, pA.z + tz))
            val s2 = project(Vec3(pB.x + tx, ty, pB.z + tz))
            drawLine(
                color = BrandSafetyOrange,
                start = s1,
                end = s2,
                strokeWidth = 2.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            )
        }
    }

    drawWall(Vec3(-halfL, 0.0, halfW), Vec3(halfL, 0.0, halfW), 0.0, 1.0)
    drawWall(Vec3(-halfL, 0.0, -halfW), Vec3(halfL, 0.0, -halfW), 0.0, -1.0)
    drawWall(Vec3(-halfL, 0.0, -halfW), Vec3(-halfL, 0.0, halfW), -1.0, 0.0)
    drawWall(Vec3(halfL, 0.0, -halfW), Vec3(halfL, 0.0, halfW), 1.0, 0.0)
}

private fun DrawScope.drawQuad(
    a: Offset,
    b: Offset,
    c: Offset,
    d: Offset,
    color: Color,
) {
    val path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(c.x, c.y)
        lineTo(d.x, d.y)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawQuadStroke(
    a: Offset,
    b: Offset,
    c: Offset,
    d: Offset,
    color: Color,
    stroke: Stroke,
) {
    val path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(c.x, c.y)
        lineTo(d.x, d.y)
        close()
    }
    drawPath(path, color = color, style = stroke)
}
