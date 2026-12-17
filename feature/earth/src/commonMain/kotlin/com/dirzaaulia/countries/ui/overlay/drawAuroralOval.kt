package com.dirzaaulia.countries.ui.overlay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.dirzaaulia.countries.domain.globe.Point3D
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.toDegrees
import com.dirzaaulia.countries.domain.globe.toRadians
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

fun DrawScope.drawAuroralOval(
    kpIndex: Double,
    sunVector: Point3D,
    waveProgress: Float,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    isDragging: Boolean = false,
) {
    if (kpIndex < 0.1) return

    val normS = sqrt(sunVector.x * sunVector.x + sunVector.y * sunVector.y + sunVector.z * sunVector.z)
    val sNorm =
        if (normS > 0.001) {
            Point3D(sunVector.x / normS, sunVector.y / normS, sunVector.z / normS)
        } else {
            Point3D(0.0, 0.0, 1.0)
        }

    val poles =
        listOf(
            80.5 to -72.5, // Geomagnetic North
            -80.5 to 107.5, // Geomagnetic South
        )

    val baseRadiusDeg = 14.5 + (kpIndex / 9.0) * 16.5
    val wavePhase = (waveProgress.toDouble() * 2.0 * PI)
    val stormFactor = (0.45f + (kpIndex.toFloat() / 9f) * 0.55f).coerceIn(0.4f, 1.0f)

    poles.forEach { (poleLat, poleLng) ->
        val (displacedLat, displacedLng) = computeDisplacedPole(poleLat, poleLng, sNorm, kpIndex)
        val geometry =
            buildCurtainGeometry(
                centerLat = displacedLat,
                centerLng = displacedLng,
                baseRadiusDeg = baseRadiusDeg,
                wavePhase = wavePhase,
                currentRadius = currentRadius,
                canvasCenter = canvasCenter,
                cosX = cosX,
                sinX = sinX,
                cosY = cosY,
                sinY = sinY,
                sNorm = sNorm,
            )

        drawCurtainPaths(geometry, stormFactor, isDragging)
        if (!isDragging) {
            drawAtmosphericRays(geometry.rayPillars, wavePhase, stormFactor)
        }
    }
}

private fun computeDisplacedPole(
    poleLat: Double,
    poleLng: Double,
    sNorm: Point3D,
    kpIndex: Double,
): Pair<Double, Double> {
    val p = latLngToCartesian(poleLat, poleLng, 1.0)
    val antiSolar = Point3D(-sNorm.x, -sNorm.y, -sNorm.z)
    val dot = antiSolar.x * p.x + antiSolar.y * p.y + antiSolar.z * p.z
    val perpX = antiSolar.x - dot * p.x
    val perpY = antiSolar.y - dot * p.y
    val perpZ = antiSolar.z - dot * p.z
    val perpLen = sqrt(perpX * perpX + perpY * perpY + perpZ * perpZ)

    if (perpLen < 0.01) return poleLat to poleLng

    val shiftRad = (3.5 + (kpIndex / 9.0) * 2.5).toRadians
    val cosShift = cos(shiftRad)
    val sinShift = sin(shiftRad)
    val uX = perpX / perpLen
    val uY = perpY / perpLen
    val uZ = perpZ / perpLen

    val cX = p.x * cosShift + uX * sinShift
    val cY = p.y * cosShift + uY * sinShift
    val cZ = p.z * cosShift + uZ * sinShift

    val shiftedLat = asin(cY.coerceIn(-1.0, 1.0)).toDegrees
    val shiftedLng = atan2(cX, cZ).toDegrees
    return shiftedLat to shiftedLng
}
