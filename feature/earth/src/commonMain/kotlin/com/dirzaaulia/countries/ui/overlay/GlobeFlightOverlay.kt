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
import androidx.compose.ui.graphics.drawscope.withTransform
import com.dirzaaulia.countries.domain.country.LatLng
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin

private fun interpolateRoutePoint(
    route: List<LatLng>,
    progress: Float,
): Pair<Double, Double> {
    val indexFloat = progress * (route.size - 1)
    val idx = indexFloat.toInt().coerceIn(0, route.size - 2)
    val frac = indexFloat - idx
    val lat = route[idx].lat + (route[idx + 1].lat - route[idx].lat) * frac
    val lng = route[idx].lng + (route[idx + 1].lng - route[idx].lng) * frac
    return lat to lng
}

internal fun DrawScope.drawFlightPathSimulator(
    flightRoute: List<LatLng>?,
    planeProgress: Float,
    isSupersonic: Boolean,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
) {
    if (flightRoute == null || flightRoute.size < 2) return

    val arcPath = Path()
    var inArc = false
    for (pt in flightRoute) {
        val p = rotateX(rotateY(latLngToCartesian(pt.lat, pt.lng, currentRadius * 1.01), cosY, sinY), cosX, sinX)
        if (p.z > 0.0) {
            val sx = canvasCenter.x + p.x.toFloat()
            val sy = canvasCenter.y - p.y.toFloat()
            if (!inArc) {
                arcPath.moveTo(sx, sy)
                inArc = true
            } else {
                arcPath.lineTo(sx, sy)
            }
        } else {
            inArc = false
        }
    }

    drawPath(arcPath, Color(0x40F59E0B), style = Stroke(width = 5f, cap = StrokeCap.Round))
    drawPath(
        arcPath,
        Color(0xFFF59E0B),
        style = Stroke(width = 2.5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)),
    )

    drawEndpointBeacon(flightRoute.first(), Color(0xFF10B981), (planeProgress * 3f) % 1f, currentRadius, canvasCenter, cosX, sinX, cosY, sinY)
    drawEndpointBeacon(flightRoute.last(), Color(0xFF38BDF8), ((planeProgress * 3f) + 0.5f) % 1f, currentRadius, canvasCenter, cosX, sinX, cosY, sinY)

    val altitudeFactor = 1.012 + 0.026 * sin(planeProgress * PI)
    val (planeLat, planeLng) = interpolateRoutePoint(flightRoute, planeProgress)
    val planeP = rotateX(rotateY(latLngToCartesian(planeLat, planeLng, currentRadius * altitudeFactor), cosY, sinY), cosX, sinX)
    if (planeP.z <= 0.0) return

    val px = canvasCenter.x + planeP.x.toFloat()
    val py = canvasCenter.y - planeP.y.toFloat()
    val (nLat, nLng) = interpolateRoutePoint(flightRoute, (planeProgress + 0.015f).coerceAtMost(1.0f))
    val nextP = rotateX(rotateY(latLngToCartesian(nLat, nLng, currentRadius * altitudeFactor), cosY, sinY), cosX, sinX)
    val headingDeg = (atan2(canvasCenter.y - nextP.y.toFloat() - py, canvasCenter.x + nextP.x.toFloat() - px) * 180.0 / PI).toFloat()

    for (step in 1..6) {
        val trailProg = (planeProgress - step * 0.012f).coerceAtLeast(0f)
        val (tLat, tLng) = interpolateRoutePoint(flightRoute, trailProg)
        val trailP = rotateX(rotateY(latLngToCartesian(tLat, tLng, currentRadius * (1.012 + 0.026 * sin(trailProg * PI))), cosY, sinY), cosX, sinX)
        if (trailP.z > 0.0) {
            val trailColor = if (isSupersonic) Color(0xFFEF4444) else Color(0xFFF59E0B)
            drawCircle(
                color = trailColor.copy(alpha = (0.55f * (1f - step / 7f)).coerceIn(0f, 1f)),
                radius = (4.5f - step * 0.5f).coerceAtLeast(1.5f),
                center = Offset(canvasCenter.x + trailP.x.toFloat(), canvasCenter.y - trailP.y.toFloat()),
            )
        }
    }

    drawAircraftSilhouette(px, py, headingDeg, planeProgress)
}

private fun DrawScope.drawEndpointBeacon(
    point: LatLng,
    color: Color,
    pulse: Float,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
) {
    val p = rotateX(rotateY(latLngToCartesian(point.lat, point.lng, currentRadius * 1.008), cosY, sinY), cosX, sinX)
    if (p.z <= 0.0) return
    val center = Offset(canvasCenter.x + p.x.toFloat(), canvasCenter.y - p.y.toFloat())
    drawCircle(color = color.copy(alpha = 0.4f), radius = 4f + pulse * 12f, center = center, style = Stroke(width = 1.5f))
    drawCircle(color = color, radius = 3.5f, center = center)
}

private fun DrawScope.drawAircraftSilhouette(
    px: Float,
    py: Float,
    headingDeg: Float,
    planeProgress: Float,
) {
    withTransform({ rotate(degrees = headingDeg, pivot = Offset(px, py)) }) {
        val airlinerPath =
            Path().apply {
                moveTo(px + 18f, py)
                cubicTo(px + 13f, py - 3f, px + 5f, py - 3.2f, px + 2f, py - 3.2f)
                lineTo(px - 7f, py - 19f)
                lineTo(px - 9.5f, py - 19f)
                lineTo(px - 7f, py - 3.2f)
                lineTo(px - 14f, py - 2.2f)
                lineTo(px - 18.5f, py - 8f)
                lineTo(px - 20.5f, py - 8f)
                lineTo(px - 19f, py)
                lineTo(px - 20.5f, py + 8f)
                lineTo(px - 18.5f, py + 8f)
                lineTo(px - 14f, py + 2.2f)
                lineTo(px - 7f, py + 3.2f)
                lineTo(px - 9.5f, py + 19f)
                lineTo(px - 7f, py + 19f)
                lineTo(px + 2f, py + 3.2f)
                cubicTo(px + 5f, py + 3.2f, px + 13f, py + 3f, px + 18f, py)
                close()
            }
        drawPath(airlinerPath, color = Color(0x66F59E0B), style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(airlinerPath, color = Color(0xFF0F172A), style = Fill)
        drawPath(airlinerPath, color = Color(0xFFFDE68A), style = Stroke(width = 1.3f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val enginePulse = (sin(planeProgress * 30.0) * 0.5 + 0.5).toFloat()
        drawCircle(color = Color(0xFF1E293B), radius = 2.4f, center = Offset(px - 2f, py - 8f))
        drawCircle(color = Color(0xFF38BDF8).copy(alpha = 0.7f + 0.3f * enginePulse), radius = 1.8f, center = Offset(px - 3.5f, py - 8f))
        drawCircle(color = Color(0xFF1E293B), radius = 2.4f, center = Offset(px - 2f, py + 8f))
        drawCircle(color = Color(0xFF38BDF8).copy(alpha = 0.7f + 0.3f * enginePulse), radius = 1.8f, center = Offset(px - 3.5f, py + 8f))
        drawLine(color = Color(0xFF38BDF8), start = Offset(px + 10f, py - 1.8f), end = Offset(px + 10f, py + 1.8f), strokeWidth = 1.5f, cap = StrokeCap.Round)

        if (sin(planeProgress * 20.0) > 0.0) {
            drawCircle(color = Color(0xFFEF4444), radius = 2.2f, center = Offset(px - 8f, py - 19f))
            drawCircle(color = Color(0xFF10B981), radius = 2.2f, center = Offset(px - 8f, py + 19f))
            drawCircle(color = Color.White, radius = 2.0f, center = Offset(px - 19f, py))
        }
    }
}
