package com.dirzaaulia.countries.ui.overlay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.dirzaaulia.countries.domain.astronomy.FinancialMarket
import com.dirzaaulia.countries.domain.astronomy.MarketStatus
import com.dirzaaulia.countries.domain.astronomy.calculateMarketStatus
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.domain.tectonic.Earthquake
import com.dirzaaulia.countries.domain.tectonic.TectonicPlate

internal fun DrawScope.drawTectonicLayer(
    plates: List<TectonicPlate>,
    earthquakes: List<Earthquake>,
    selectedPlateId: String?,
    selectedEarthquakeId: String?,
    minMagnitudeFilter: Double,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    strobeAlpha: Float = 1.0f,
    beaconPulse: Float = 8.0f,
) {
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
    plates.forEach { plate ->
        val isSelected = plate.id == selectedPlateId
        val strokeColor =
            when (plate.id) {
                "pacific" -> Color(0xFFEF4444)
                "nazca", "cocos", "philippine_sea" -> Color(0xFFF97316)
                else -> Color(0xFFEAB308)
            }
        plate.boundaries.forEach { boundary ->
            val path = Path()
            var inPath = false
            for (i in boundary.indices) {
                val point = boundary[i]
                val p = rotateX(rotateY(latLngToCartesian(point.lat, point.lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
                if (p.z > 0.0) {
                    val sx = canvasCenter.x + p.x.toFloat()
                    val sy = canvasCenter.y - p.y.toFloat()
                    if (!inPath) {
                        path.moveTo(sx, sy)
                        inPath = true
                    } else {
                        path.lineTo(sx, sy)
                    }
                } else {
                    inPath = false
                }
            }
            if (!path.isEmpty) {
                if (isSelected || plate.id == "pacific") {
                    drawPath(path, Color(0x44EF4444), style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                drawPath(
                    path = path,
                    color = if (isSelected) Color.White else strokeColor,
                    style = Stroke(width = if (isSelected) 3.5f else 2.2f, pathEffect = dashEffect, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }

    earthquakes.forEach { quake ->
        if (quake.magnitude < minMagnitudeFilter) return@forEach
        val p = rotateX(rotateY(latLngToCartesian(quake.lat, quake.lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
        if (p.z <= 0.0) return@forEach
        val pos = Offset(canvasCenter.x + p.x.toFloat(), canvasCenter.y - p.y.toFloat())
        val isSelected = quake.id == selectedEarthquakeId
        val depthColor =
            when {
                quake.depthKm < 70.0 -> Color(0xFFEF4444)
                quake.depthKm <= 300.0 -> Color(0xFFF59E0B)
                else -> Color(0xFF6366F1)
            }
        val baseRadius = (8.0f + (quake.magnitude.toFloat() - 4.5f) * 4.0f).coerceIn(8.0f, 30.0f)
        if (quake.tsunamiAlert) {
            drawCircle(color = Color(0x66EF4444), radius = baseRadius + beaconPulse, center = pos, style = Stroke(width = 2.0f))
        }
        drawCircle(color = depthColor.copy(alpha = 0.25f * strobeAlpha), radius = if (isSelected) baseRadius * 2.2f else baseRadius * 1.5f, center = pos)
        drawCircle(color = if (isSelected) Color.White else depthColor, radius = if (isSelected) baseRadius * 1.2f else baseRadius, center = pos, style = Stroke(width = 2.0f))
        drawCircle(color = Color.White, radius = 3.5f, center = pos)
    }
}

internal fun DrawScope.drawStockExchangesLayer(
    markets: List<FinancialMarket>,
    selectedMarketId: String?,
    currentUtcMillis: Long,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    strobeAlpha: Float = 1.0f,
    beaconPulse: Float = 8.0f,
) {
    val utcMillis = ((currentUtcMillis % 86_400_000L) + 86_400_000L) % 86_400_000L
    val utcHour = utcMillis / 3_600_000.0

    markets.forEach { market ->
        val p = rotateX(rotateY(latLngToCartesian(market.lat, market.lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
        if (p.z <= 0.0) return@forEach
        val pos = Offset(canvasCenter.x + p.x.toFloat(), canvasCenter.y - p.y.toFloat())
        val isSelected = market.id == selectedMarketId
        val status = calculateMarketStatus(market, utcHour)
        val (statusColor, baseRadius) =
            when (status) {
                MarketStatus.OPEN -> Color(0xFF10B981) to 12.0f
                MarketStatus.OPENING_SOON -> Color(0xFFF59E0B) to 9.0f
                MarketStatus.CLOSED -> Color(0xFF64748B) to 7.0f
            }
        if (status == MarketStatus.OPEN) {
            drawCircle(color = statusColor.copy(alpha = 0.35f * strobeAlpha), radius = baseRadius + beaconPulse, center = pos)
        }
        drawCircle(color = statusColor.copy(alpha = if (isSelected) 0.5f else 0.3f), radius = if (isSelected) baseRadius * 1.8f else baseRadius * 1.3f, center = pos)
        drawCircle(color = if (isSelected) Color.White else statusColor, radius = if (isSelected) baseRadius * 1.1f else baseRadius, center = pos, style = Stroke(width = 2.0f))
        drawCircle(color = Color.White, radius = 3.0f, center = pos)
    }
}
