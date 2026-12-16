package com.dirzaaulia.countries.ui.overlay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.domain.globe.Point3D
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.ui.solarsystem.drawDeepSpaceStarfield as drawSolarDeepSpaceStarfield

internal fun DrawScope.drawDeepSpaceStarfield(
    starTwinkle: Float,
    occludeR2: Float,
    canvasCenter: Offset,
    canvasSize: Size,
    cameraYaw: Float = 0f,
    cameraPitch: Float = 0f,
) = drawSolarDeepSpaceStarfield(
    starTwinkle = starTwinkle,
    occludeR2 = occludeR2,
    canvasCenter = canvasCenter,
    canvasSize = canvasSize,
    cameraYaw = cameraYaw,
    cameraPitch = cameraPitch,
)

internal fun DrawScope.drawCartographicBorders(
    countries: List<Country>,
    selectedCountryId: String?,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    sunVector: Point3D,
    daylightBordersPath: Path,
    nightBordersPath: Path,
    isDragging: Boolean = false,
) {
    daylightBordersPath.reset()
    nightBordersPath.reset()
    val colorDayCore = Color(0xFF0F172A)
    val colorDayHalo = Color(0x33000000)
    val colorNightCore = Color(0xFFF8FAFC)
    val colorNightHalo = Color(0x8038BDF8)
    val rDouble = currentRadius.toDouble()

    countries.forEach { country ->
        if (country.id == selectedCountryId) return@forEach
        val polyList =
            country.unitPolygons.ifEmpty {
                country.polygons.map { poly -> poly.map { latLngToCartesian(it.lat, it.lng, 1.0) } }
            }
        polyList.forEach { polygon ->
            val size = polygon.size
            for (i in 0 until size) {
                val uA = polygon[i]
                val uB = polygon[(i + 1) % size]
                val pA = rotateX(rotateY(uA, cosY, sinY), cosX, sinX)
                val pB = rotateX(rotateY(uB, cosY, sinY), cosX, sinX)
                if (pA.z <= -0.02 || pB.z <= -0.02) continue

                val sxA = (canvasCenter.x + pA.x * rDouble).toFloat()
                val syA = (canvasCenter.y - pA.y * rDouble).toFloat()
                val sxB = (canvasCenter.x + pB.x * rDouble).toFloat()
                val syB = (canvasCenter.y - pB.y * rDouble).toFloat()
                val sA = uA.x * sunVector.x + uA.y * sunVector.y + uA.z * sunVector.z
                val sB = uB.x * sunVector.x + uB.y * sunVector.y + uB.z * sunVector.z

                if (isDragging) {
                    val targetPath = if (sA + sB >= 0.0) daylightBordersPath else nightBordersPath
                    targetPath.moveTo(sxA, syA)
                    targetPath.lineTo(sxB, syB)
                } else if (sA >= 0.04 && sB >= 0.04) {
                    daylightBordersPath.moveTo(sxA, syA)
                    daylightBordersPath.lineTo(sxB, syB)
                } else if (sA <= -0.04 && sB <= -0.04) {
                    nightBordersPath.moveTo(sxA, syA)
                    nightBordersPath.lineTo(sxB, syB)
                } else {
                    val tA = ((sA + 0.04) / 0.08).coerceIn(0.0, 1.0).toFloat()
                    val tB = ((sB + 0.04) / 0.08).coerceIn(0.0, 1.0).toFloat()
                    val p1 = Offset(sxA, syA)
                    val p2 = Offset(sxB, syB)
                    drawLine(
                        brush = Brush.linearGradient(listOf(lerp(colorNightHalo, colorDayHalo, tA), lerp(colorNightHalo, colorDayHalo, tB)), p1, p2),
                        start = p1,
                        end = p2,
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        brush = Brush.linearGradient(listOf(lerp(colorNightCore, colorDayCore, tA), lerp(colorNightCore, colorDayCore, tB)), p1, p2),
                        start = p1,
                        end = p2,
                        strokeWidth = 1.3f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }

    drawPath(daylightBordersPath, colorDayHalo, style = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(daylightBordersPath, colorDayCore, style = Stroke(width = 1.3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(nightBordersPath, colorNightHalo, style = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(nightBordersPath, colorNightCore, style = Stroke(width = 1.3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

internal fun DrawScope.drawCountryHighlights(
    countries: List<Country>,
    highlightCountryId: String?,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    strobeAlpha: Float,
    isQuizSuccess: Boolean,
    isQuizTarget: Boolean,
) {
    val highlightCountry = countries.find { it.id == highlightCountryId } ?: return
    val auraFillColor =
        when {
            isQuizSuccess -> Color(0x5510B981)
            isQuizTarget -> Color(0x44F59E0B)
            else -> Color(0x4438BDF8)
        }
    val auraOuterGlow =
        when {
            isQuizSuccess -> Color(0x6610B981)
            isQuizTarget -> Color(0x66F59E0B)
            else -> Color(0x5538BDF8)
        }
    val auraCoreStroke =
        when {
            isQuizSuccess -> Color(0xFF10B981)
            isQuizTarget -> Color(0xFFF59E0B)
            else -> Color(0xFF38BDF8)
        }

    highlightCountry.polygons.forEach { polygon ->
        val selectedPath = Path()
        var inPath = false
        for (i in polygon.indices) {
            val latLng = polygon[i]
            val p = rotateX(rotateY(latLngToCartesian(latLng.lat, latLng.lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
            if (p.z > 0.0) {
                val sx = canvasCenter.x + p.x.toFloat()
                val sy = canvasCenter.y - p.y.toFloat()
                if (!inPath) {
                    selectedPath.moveTo(sx, sy)
                    inPath = true
                } else {
                    selectedPath.lineTo(sx, sy)
                }
            } else {
                inPath = false
            }
        }
        if (inPath) {
            selectedPath.close()
            drawPath(selectedPath, auraFillColor.copy(alpha = strobeAlpha * 0.45f), style = Fill)
        }
        drawPath(selectedPath, auraOuterGlow, style = Stroke(width = 5.0f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(selectedPath, auraCoreStroke, style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
