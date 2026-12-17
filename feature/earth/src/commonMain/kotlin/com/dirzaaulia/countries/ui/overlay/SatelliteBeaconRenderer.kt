package com.dirzaaulia.countries.ui.overlay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.domain.satellite.SatelliteTelemetry
import com.dirzaaulia.countries.domain.satellite.SatelliteType

internal fun DrawScope.drawSatelliteBeacon(
    sat: SatelliteTelemetry,
    isSelected: Boolean,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    strobeAlpha: Float,
    textMeasurer: TextMeasurer,
    isDragging: Boolean,
    onSatPosCalculated: (String, Offset) -> Unit,
) {
    val isJwst = sat.type == SatelliteType.DEEP_SPACE_OBSERVATORY
    val satRadius = if (isJwst) currentRadius * 1.35f else currentRadius * getSatelliteAltitudeFactor(sat.id)
    val p3d = latLngToCartesian(sat.lat, sat.lng, satRadius.toDouble())
    val p = rotateX(rotateY(p3d, cosY, sinY), cosX, sinX)

    if (p.z > 0.0 || isJwst) {
        val sx = canvasCenter.x + p.x.toFloat()
        val sy = canvasCenter.y - p.y.toFloat()
        val pos = Offset(sx, sy)
        onSatPosCalculated(sat.id, pos)

        val mainColor = getSatelliteColor(sat.id)

        if (!isDragging) {
            drawCircle(
                color = mainColor.copy(alpha = strobeAlpha * 0.40f),
                radius = if (isSelected) 22f else 14f,
                center = pos,
            )
        }

        if (isJwst) {
            drawJwstObservatoryIcon(pos = pos)
        } else {
            drawStandardSatelliteIcon(pos = pos, mainColor = mainColor)
        }

        val textResult =
            textMeasurer.measure(
                text = sat.acronym,
                style = TextStyle(color = mainColor, fontSize = 9.sp, fontWeight = FontWeight.Bold),
            )
        drawText(textResult, topLeft = Offset(pos.x + 14f, pos.y - textResult.size.height / 2f))
    }
}

private fun DrawScope.drawJwstObservatoryIcon(pos: Offset) {
    val mirrorColor = Color(0xFFF59E0B)
    val shieldColor = Color(0xFFE2E8F0)

    val shieldPath = Path()
    shieldPath.moveTo(pos.x - 14f, pos.y)
    shieldPath.lineTo(pos.x, pos.y - 8f)
    shieldPath.lineTo(pos.x + 14f, pos.y)
    shieldPath.lineTo(pos.x, pos.y + 8f)
    shieldPath.close()
    drawPath(path = shieldPath, color = shieldColor.copy(alpha = 0.6f))
    drawPath(path = shieldPath, color = mirrorColor, style = Stroke(width = 1.5f))

    drawCircle(color = mirrorColor, radius = 5f, center = pos)
    drawCircle(color = Color.White, radius = 2f, center = pos)
}

private fun DrawScope.drawStandardSatelliteIcon(
    pos: Offset,
    mainColor: Color,
) {
    drawLine(
        color = mainColor.copy(alpha = 0.95f),
        start = Offset(pos.x - 12f, pos.y),
        end = Offset(pos.x + 12f, pos.y),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round,
    )
    drawCircle(color = Color.White, radius = 3.5f, center = pos)
    drawCircle(color = mainColor, radius = 2.0f, center = pos)
}

internal fun getSatelliteAltitudeFactor(satelliteId: String): Float =
    when (satelliteId) {
        "ISS" -> 1.066f
        "CSS" -> 1.061f
        "HST" -> 1.085f
        "JWST" -> 1.350f
        else -> 1.070f
    }

internal fun getSatelliteColor(satelliteId: String): Color =
    when (satelliteId) {
        "ISS" -> Color(0xFF38BDF8)
        "CSS" -> Color(0xFFF59E0B)
        "HST" -> Color(0xFFA855F7)
        "JWST" -> Color(0xFFEAB308)
        "TERRA" -> Color(0xFF10B981)
        "AQUA" -> Color(0xFF06B6D4)
        "AURA" -> Color(0xFF818CF8)
        "LDST8" -> Color(0xFF34D399)
        "LDST9" -> Color(0xFF2DD4BF)
        "ICEST2" -> Color(0xFF67E8F9)
        "OCO2" -> Color(0xFFA3E635)
        "TESS" -> Color(0xFFFB7185)
        "SMAP" -> Color(0xFFF97316)
        else -> Color(0xFF38BDF8)
    }
