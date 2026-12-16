package com.dirzaaulia.countries.ui.overlay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.dirzaaulia.countries.domain.comparison.projectTransposedPolygon
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.domain.country.ISSTelemetry
import com.dirzaaulia.countries.domain.country.NasaNaturalEvent
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.domain.globe.toDegrees
import com.dirzaaulia.countries.domain.globe.toRadians
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawNasaHazards(
    hazards: List<NasaNaturalEvent>,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    strobeAlpha: Float,
    beaconPulse: Float,
) {
    hazards.forEach { hazard ->
        val p = rotateX(rotateY(latLngToCartesian(hazard.lat, hazard.lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
        if (p.z <= 0.0) return@forEach
        val center = Offset(canvasCenter.x + p.x.toFloat(), canvasCenter.y - p.y.toFloat())
        val hazardColor =
            when {
                hazard.category.contains("Volcano", ignoreCase = true) -> Color(0xFFEF4444)
                hazard.category.contains("Fire", ignoreCase = true) -> Color(0xFFF97316)
                hazard.category.contains("Storm", ignoreCase = true) ||
                    hazard.category.contains("Cyclone", ignoreCase = true) -> Color(0xFFA855F7)
                hazard.category.contains("Ice", ignoreCase = true) -> Color(0xFF38BDF8)
                else -> Color(0xFF06B6D4)
            }

        drawCircle(color = hazardColor.copy(alpha = 0.28f * strobeAlpha), radius = beaconPulse * 2.2f + 6f, center = center)
        drawCircle(color = hazardColor.copy(alpha = 0.65f), radius = 11f, center = center, style = Stroke(width = 2.0f))
        drawCircle(color = hazardColor, radius = 7.5f, center = center)
        drawCircle(color = Color.White, radius = 3.5f, center = center)
    }
}

internal fun DrawScope.drawISSTracker(
    issTelemetry: ISSTelemetry?,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    strobeAlpha: Float,
    onIssPosCalculated: (Offset?) -> Unit,
) {
    if (issTelemetry == null) {
        onIssPosCalculated(null)
        return
    }

    val issRadius = currentRadius * 1.066
    val orbitPath = Path()
    var inOrbit = false
    val incRad = 51.6.toRadians
    val lat0Rad = issTelemetry.latitude.toRadians.coerceIn(-incRad + 0.001, incRad - 0.001)
    val u0 = asin((sin(lat0Rad) / sin(incRad)).coerceIn(-1.0, 1.0))

    for (step in 0..72) {
        val t = step * (92.9 / 72.0)
        val u = u0 + (step * (2 * PI / 72.0))
        val orbitLat = asin((sin(incRad) * sin(u)).coerceIn(-1.0, 1.0)).toDegrees
        val earthRotDeg = t * (360.0 / 1440.0)
        val orbitLng = ((issTelemetry.longitude + (u - u0).toDegrees * cos(incRad) - earthRotDeg + 540.0) % 360.0) - 180.0
        val op = rotateX(rotateY(latLngToCartesian(orbitLat, orbitLng, issRadius), cosY, sinY), cosX, sinX)
        if (op.z > 0.0) {
            val ox = canvasCenter.x + op.x.toFloat()
            val oy = canvasCenter.y - op.y.toFloat()
            if (!inOrbit) {
                orbitPath.moveTo(ox, oy)
                inOrbit = true
            } else {
                orbitPath.lineTo(ox, oy)
            }
        } else {
            inOrbit = false
        }
    }

    drawPath(orbitPath, Color(0x3338BDF8), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
    drawPath(
        orbitPath,
        Color(0x8838BDF8),
        style = Stroke(width = 1.8f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)),
    )

    val p = rotateX(rotateY(latLngToCartesian(issTelemetry.latitude, issTelemetry.longitude, issRadius), cosY, sinY), cosX, sinX)
    if (p.z > 0.0) {
        val pos = Offset(canvasCenter.x + p.x.toFloat(), canvasCenter.y - p.y.toFloat())
        onIssPosCalculated(pos)
        drawCircle(color = Color(0x3338BDF8).copy(alpha = strobeAlpha * 0.7f), radius = 28f, center = pos)
        drawCircle(color = Color(0x8838BDF8), radius = 18f, center = pos, style = Stroke(width = 2.0f))
        drawCircle(color = Color(0xAA38BDF8), radius = 11f, center = pos)
        drawCircle(color = Color.White, radius = 5.0f, center = pos)
        drawCircle(color = Color.White, radius = 2.2f, center = pos)
    } else {
        onIssPosCalculated(null)
    }
}

internal fun DrawScope.drawTrueSizeComparisonOverlay(
    countryA: Country,
    countryB: Country,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    strobeAlpha: Float = 1.0f,
) {
    val centerB = rotateX(rotateY(latLngToCartesian(countryB.center.lat, countryB.center.lng, 1.0), cosY, sinY), cosX, sinX)
    if (centerB.z <= -0.1) return

    val transposedPolygons = projectTransposedPolygon(countryA, countryB.center)
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)

    for (polygon in transposedPolygons) {
        val overlayPath = Path()
        var inPath = false
        for (i in polygon.indices) {
            val point = polygon[i]
            val p = rotateX(rotateY(latLngToCartesian(point.lat, point.lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
            if (p.z > 0.0) {
                val sx = canvasCenter.x + p.x.toFloat()
                val sy = canvasCenter.y - p.y.toFloat()
                if (!inPath) {
                    overlayPath.moveTo(sx, sy)
                    inPath = true
                } else {
                    overlayPath.lineTo(sx, sy)
                }
            } else {
                inPath = false
            }
        }
        if (inPath) {
            overlayPath.close()
            drawPath(overlayPath, Color(0x2638BDF8).copy(alpha = 0.25f * strobeAlpha), style = Fill)
            drawPath(overlayPath, Color(0x6638BDF8), style = Stroke(width = 5.0f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(overlayPath, Color(0xFF38BDF8), style = Stroke(width = 2.5f, pathEffect = dashEffect, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
