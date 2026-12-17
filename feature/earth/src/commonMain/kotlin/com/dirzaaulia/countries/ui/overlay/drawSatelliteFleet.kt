package com.dirzaaulia.countries.ui.overlay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.domain.satellite.SatelliteTelemetry

fun DrawScope.drawSatelliteFleet(
    fleet: List<SatelliteTelemetry>,
    selectedSatellite: SatelliteTelemetry?,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    strobeAlpha: Float,
    textMeasurer: TextMeasurer,
    isDragging: Boolean = false,
    onSatPosCalculated: (String, Offset) -> Unit,
) {
    // 1. Render Concurrent 3D Hovering Orbital Trajectories for All Satellites
    fleet.forEach { sat ->
        val isSelected = selectedSatellite?.id == sat.id
        val hasSelection = selectedSatellite != null
        val alphaMult =
            when {
                isSelected -> 1.0f
                !hasSelection -> 0.70f
                else -> 0.28f
            }
        drawHoveringOrbit(
            sat = sat,
            currentRadius = currentRadius,
            canvasCenter = canvasCenter,
            cosX = cosX,
            sinX = sinX,
            cosY = cosY,
            sinY = sinY,
            isDragging = isDragging,
            alphaMultiplier = alphaMult,
            drawTether = isSelected || (!hasSelection && sat.id == "ISS"),
        )
    }

    // 2. Render Satellite Beacons in 3D Space
    fleet.forEach { sat ->
        drawSatelliteBeacon(
            sat = sat,
            isSelected = selectedSatellite?.id == sat.id,
            currentRadius = currentRadius,
            canvasCenter = canvasCenter,
            cosX = cosX,
            sinX = sinX,
            cosY = cosY,
            sinY = sinY,
            strobeAlpha = strobeAlpha,
            textMeasurer = textMeasurer,
            isDragging = isDragging,
            onSatPosCalculated = onSatPosCalculated,
        )
    }
}

private fun DrawScope.drawHoveringOrbit(
    sat: SatelliteTelemetry,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    isDragging: Boolean,
    alphaMultiplier: Float = 1.0f,
    drawTether: Boolean = true,
) {
    if (sat.groundTrack.isEmpty()) return

    val altFactor = getSatelliteAltitudeFactor(sat.id)
    val orbitRadius = currentRadius * altFactor
    val mainColor = getSatelliteColor(sat.id)
    val orbitPath = Path()
    var firstPoint = true

    sat.groundTrack.forEach { coord ->
        val p3d = latLngToCartesian(coord.lat, coord.lng, orbitRadius.toDouble())
        val p = rotateX(rotateY(p3d, cosY, sinY), cosX, sinX)
        if (p.z > 0.0) {
            val sx = canvasCenter.x + p.x.toFloat()
            val sy = canvasCenter.y - p.y.toFloat()
            if (firstPoint) {
                orbitPath.moveTo(sx, sy)
                firstPoint = false
            } else {
                orbitPath.lineTo(sx, sy)
            }
        } else {
            firstPoint = true
        }
    }

    if (!orbitPath.isEmpty) {
        if (!isDragging) {
            drawPath(
                path = orbitPath,
                color = mainColor.copy(alpha = 0.25f * alphaMultiplier),
                style = Stroke(width = 3.5f, cap = StrokeCap.Round),
            )
        }
        drawPath(
            path = orbitPath,
            color = mainColor.copy(alpha = 0.85f * alphaMultiplier),
            style =
                Stroke(
                    width = 1.8f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                ),
        )
    }

    if (!isDragging && drawTether) {
        drawNadirTether(sat, currentRadius, orbitRadius, canvasCenter, cosX, sinX, cosY, sinY, mainColor)
    }
}

private fun DrawScope.drawNadirTether(
    sat: SatelliteTelemetry,
    currentRadius: Float,
    orbitRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    color: Color,
) {
    val pGround = rotateX(rotateY(latLngToCartesian(sat.lat, sat.lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
    val pHover = rotateX(rotateY(latLngToCartesian(sat.lat, sat.lng, orbitRadius.toDouble()), cosY, sinY), cosX, sinX)

    if (pGround.z > 0.0 && pHover.z > 0.0) {
        val groundPos = Offset(canvasCenter.x + pGround.x.toFloat(), canvasCenter.y - pGround.y.toFloat())
        val hoverPos = Offset(canvasCenter.x + pHover.x.toFloat(), canvasCenter.y - pHover.y.toFloat())

        drawLine(
            color = color.copy(alpha = 0.40f),
            start = groundPos,
            end = hoverPos,
            strokeWidth = 1.2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f),
        )
        drawCircle(
            color = color.copy(alpha = 0.35f),
            radius = 3.0f,
            center = groundPos,
        )
    }
}
