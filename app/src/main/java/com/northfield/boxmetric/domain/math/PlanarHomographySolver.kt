package com.northfield.boxmetric.domain.math

import com.northfield.boxmetric.domain.model.HomographyCalibrationResult
import com.northfield.boxmetric.domain.model.NormalizedPoint
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Pure-Kotlin 2D planar homography solver calibrated against an ISO/IEC 7810 ID-1 reference card
 * (85.60 mm x 53.98 mm). Maps normalized image-plane coordinates to physical millimeter coordinates.
 */
object PlanarHomographySolver {
    const val CARD_LENGTH_MM = 85.60
    const val CARD_WIDTH_MM = 53.98
    const val CARD_ASPECT_RATIO = CARD_LENGTH_MM / CARD_WIDTH_MM

    private const val MIN_AREA_THRESHOLD = 1e-5
    private const val SINGULAR_EPSILON = 1e-10
    private const val MAX_ASPECT_DISTORTION_PCT = 45.0

    /**
     * Default normalized viewport card corners [TL, TR, BR, BL] and parcel footprint corners [TL, TR, BR, BL].
     */
    val defaultCardCorners: List<NormalizedPoint> = listOf(
        NormalizedPoint(0.16f, 0.62f),
        NormalizedPoint(0.36f, 0.62f),
        NormalizedPoint(0.36f, 0.74f),
        NormalizedPoint(0.16f, 0.74f),
    )

    val defaultParcelCorners: List<NormalizedPoint> = listOf(
        NormalizedPoint(0.42f, 0.24f),
        NormalizedPoint(0.84f, 0.24f),
        NormalizedPoint(0.84f, 0.66f),
        NormalizedPoint(0.42f, 0.66f),
    )

    fun solveAndMeasure(
        cardCorners: List<NormalizedPoint>,
        parcelCorners: List<NormalizedPoint>,
        viewportAspectRatio: Double = 1.0,
    ): HomographyCalibrationResult {
        if (cardCorners.size != 4 || parcelCorners.size != 4) {
            return invalidResult("Expected 4 card corners and 4 parcel corners")
        }

        val scaledCard = cardCorners.map { it.x.toDouble() * viewportAspectRatio to it.y.toDouble() }
        val scaledParcel = parcelCorners.map { it.x.toDouble() * viewportAspectRatio to it.y.toDouble() }

        if (!isStrictlyConvexQuad(scaledCard)) {
            return invalidResult("Card corners must form a convex quadrilateral")
        }
        if (!isStrictlyConvexQuad(scaledParcel)) {
            return invalidResult("Parcel corners must form a convex quadrilateral")
        }

        val worldCard = listOf(
            0.0 to 0.0,
            CARD_LENGTH_MM to 0.0,
            CARD_LENGTH_MM to CARD_WIDTH_MM,
            0.0 to CARD_WIDTH_MM,
        )

        val h = computeHomography(scaledCard, worldCard)
            ?: return invalidResult("Singular card homography matrix")

        val worldParcel = scaledParcel.map { (u, v) ->
            projectPoint(h, u, v) ?: return invalidResult("Parcel point maps near infinity")
        }

        val topEdge = distance(worldParcel[0], worldParcel[1])
        val bottomEdge = distance(worldParcel[3], worldParcel[2])
        val leftEdge = distance(worldParcel[0], worldParcel[3])
        val rightEdge = distance(worldParcel[1], worldParcel[2])

        val dimA = ((topEdge + bottomEdge) / 2.0).coerceIn(10.0, 3000.0)
        val dimB = ((leftEdge + rightEdge) / 2.0).coerceIn(10.0, 3000.0)
        val lengthMm = max(dimA, dimB)
        val widthMm = min(dimA, dimB)

        val pixelWidth = (distance(scaledCard[0], scaledCard[1]) + distance(scaledCard[3], scaledCard[2])) / 2.0
        val pixelHeight = (distance(scaledCard[0], scaledCard[3]) + distance(scaledCard[1], scaledCard[2])) / 2.0
        val observedAspect = if (pixelHeight > 1e-6) pixelWidth / pixelHeight else 0.0
        val errorPct = abs(observedAspect - CARD_ASPECT_RATIO) / CARD_ASPECT_RATIO * 100.0

        val isGeomValid = errorPct <= MAX_ASPECT_DISTORTION_PCT &&
            lengthMm.isFinite() &&
            widthMm.isFinite()

        val reason = if (isGeomValid) {
            "ISO ID-1 Card Locked (85.60 × 53.98 mm)"
        } else {
            "Tilt angle too steep — align card flatter"
        }

        return HomographyCalibrationResult(
            matrix = h,
            isValid = isGeomValid,
            parcelLengthMm = lengthMm,
            parcelWidthMm = widthMm,
            geometryErrorPct = errorPct,
            statusReason = reason,
        )
    }

    fun computeHomography(
        src: List<Pair<Double, Double>>,
        dst: List<Pair<Double, Double>>,
    ): DoubleArray? {
        if (src.size != 4 || dst.size != 4) return null

        val a = Array(8) { DoubleArray(8) }
        val b = DoubleArray(8)

        for (i in 0 until 4) {
            val (u, v) = src[i]
            val (x, y) = dst[i]

            val r1 = 2 * i
            a[r1][0] = u
            a[r1][1] = v
            a[r1][2] = 1.0
            a[r1][3] = 0.0
            a[r1][4] = 0.0
            a[r1][5] = 0.0
            a[r1][6] = -u * x
            a[r1][7] = -v * x
            b[r1] = x

            val r2 = 2 * i + 1
            a[r2][0] = 0.0
            a[r2][1] = 0.0
            a[r2][2] = 0.0
            a[r2][3] = u
            a[r2][4] = v
            a[r2][5] = 1.0
            a[r2][6] = -u * y
            a[r2][7] = -v * y
            b[r2] = y
        }

        val h8 = solveLinearSystem(a, b) ?: return null
        return doubleArrayOf(
            h8[0], h8[1], h8[2],
            h8[3], h8[4], h8[5],
            h8[6], h8[7], 1.0,
        )
    }

    fun projectPoint(
        h: DoubleArray,
        u: Double,
        v: Double,
    ): Pair<Double, Double>? {
        if (h.size != 9) return null
        val w = h[6] * u + h[7] * v + h[8]
        if (abs(w) < SINGULAR_EPSILON) return null
        val x = (h[0] * u + h[1] * v + h[2]) / w
        val y = (h[3] * u + h[4] * v + h[5]) / w
        if (!x.isFinite() || !y.isFinite()) return null
        return x to y
    }

    private fun solveLinearSystem(
        matrix: Array<DoubleArray>,
        rhs: DoubleArray,
    ): DoubleArray? {
        val n = rhs.size
        val a = Array(n) { row -> matrix[row].copyOf() }
        val b = rhs.copyOf()

        for (col in 0 until n) {
            var pivotRow = col
            var maxVal = abs(a[col][col])
            for (row in col + 1 until n) {
                val candidate = abs(a[row][col])
                if (candidate > maxVal) {
                    maxVal = candidate
                    pivotRow = row
                }
            }
            if (maxVal < SINGULAR_EPSILON) return null

            if (pivotRow != col) {
                val tmpRow = a[col]
                a[col] = a[pivotRow]
                a[pivotRow] = tmpRow
                val tmpB = b[col]
                b[col] = b[pivotRow]
                b[pivotRow] = tmpB
            }

            val pivot = a[col][col]
            for (row in col + 1 until n) {
                val factor = a[row][col] / pivot
                if (factor == 0.0) continue
                for (j in col until n) {
                    a[row][j] -= factor * a[col][j]
                }
                b[row] -= factor * b[col]
            }
        }

        val x = DoubleArray(n)
        for (row in n - 1 downTo 0) {
            var sum = b[row]
            for (j in row + 1 until n) {
                sum -= a[row][j] * x[j]
            }
            val diag = a[row][row]
            if (abs(diag) < SINGULAR_EPSILON) return null
            x[row] = sum / diag
        }
        return x
    }

    fun isStrictlyConvexQuad(pts: List<Pair<Double, Double>>): Boolean {
        if (pts.size != 4) return false
        var sign = 0
        var area = 0.0
        for (i in 0 until 4) {
            val p0 = pts[i]
            val p1 = pts[(i + 1) % 4]
            val p2 = pts[(i + 2) % 4]
            area += p0.first * p1.second - p1.first * p0.second
            val cross = (p1.first - p0.first) * (p2.second - p1.second) -
                (p1.second - p0.second) * (p2.first - p1.first)
            if (abs(cross) < 1e-9) return false
            val curSign = if (cross > 0) 1 else -1
            if (sign == 0) {
                sign = curSign
            } else if (sign != curSign) {
                return false
            }
        }
        return abs(area) * 0.5 > MIN_AREA_THRESHOLD
    }

    private fun distance(
        a: Pair<Double, Double>,
        b: Pair<Double, Double>,
    ): Double = hypot(b.first - a.first, b.second - a.second)

    private fun invalidResult(reason: String): HomographyCalibrationResult =
        HomographyCalibrationResult(
            matrix = null,
            isValid = false,
            parcelLengthMm = 0.0,
            parcelWidthMm = 0.0,
            geometryErrorPct = 100.0,
            statusReason = reason,
        )
}
