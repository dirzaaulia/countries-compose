package com.dirzaaulia.countries.ui.overlay

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.globe.Point3D
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.domain.globe.toRadians
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal fun DrawScope.drawTimezoneMeridians(
    selectedMeridianOffset: Int?,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
    textMeasurer: TextMeasurer,
) {
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
    val selectedColor = Color(0xFF10B981)

    for (m in -12..11) {
        val lng = m * 15.0
        val isPrime = m == 0
        val isDateLine = m == -12 || m == 12
        val isSelected = selectedMeridianOffset == m

        val path = Path()
        var inPath = false
        for (latDeg in -85..85 step 5) {
            val p = rotateX(rotateY(latLngToCartesian(latDeg.toDouble(), lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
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

        if (inPath) {
            val strokeColor =
                when {
                    isSelected -> selectedColor
                    isPrime -> Color(0xFF38BDF8)
                    isDateLine -> Color(0xFFF59E0B)
                    else -> Color(0x4438BDF8)
                }
            val strokeWidth =
                when {
                    isSelected -> 3.0f
                    isPrime || isDateLine -> 2.2f
                    else -> 1.0f
                }
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(width = strokeWidth, pathEffect = if (isPrime || isDateLine || isSelected) dashEffect else null, cap = StrokeCap.Round),
            )
        }

        val pEq = rotateX(rotateY(latLngToCartesian(0.0, lng, currentRadius.toDouble()), cosY, sinY), cosX, sinX)
        if (pEq.z > 0.15) {
            val sx = canvasCenter.x + pEq.x.toFloat()
            val sy = canvasCenter.y - pEq.y.toFloat()
            val label =
                if (m == 0) {
                    "UTC+0"
                } else if (m > 0) {
                    "UTC+$m"
                } else {
                    "UTC$m"
                }
            val textResult =
                textMeasurer.measure(
                    text = label,
                    style = TextStyle(color = if (isSelected) selectedColor else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                )
            val badgeWidth = textResult.size.width + 12f
            val badgeHeight = textResult.size.height + 6f
            val badgeOffset = Offset(sx - badgeWidth / 2f, sy - badgeHeight / 2f)
            drawRoundRect(
                color = if (isSelected) Color(0xDD0F172A) else Color(0xAA09111E),
                topLeft = badgeOffset,
                size = Size(badgeWidth, badgeHeight),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawRoundRect(
                color = if (isSelected) selectedColor else Color(0x6638BDF8),
                topLeft = badgeOffset,
                size = Size(badgeWidth, badgeHeight),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 1f),
            )
            drawText(textLayoutResult = textResult, topLeft = Offset(badgeOffset.x + 6f, badgeOffset.y + 3f))
        }
    }
}

internal fun DrawScope.drawTwilightBands(
    sunVector: Point3D,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
) {
    val normS = sqrt(sunVector.x * sunVector.x + sunVector.y * sunVector.y + sunVector.z * sunVector.z)
    if (normS < 0.001) return
    val s = Point3D(sunVector.x / normS, sunVector.y / normS, sunVector.z / normS)
    val a = if (abs(s.y) < 0.9) Point3D(0.0, 1.0, 0.0) else Point3D(1.0, 0.0, 0.0)
    val uX = a.y * s.z - a.z * s.y
    val uY = a.z * s.x - a.x * s.z
    val uZ = a.x * s.y - a.y * s.x
    val normU = sqrt(uX * uX + uY * uY + uZ * uZ)
    val u = Point3D(uX / normU, uY / normU, uZ / normU)
    val v = Point3D(s.y * u.z - s.z * u.y, s.z * u.x - s.x * u.z, s.x * u.y - s.y * u.x)

    val goldenTopRad = 6.0.toRadians
    val goldenBottomRad = (-4.0).toRadians
    val blueBottomRad = (-6.0).toRadians

    drawTwilightRibbon(goldenTopRad, goldenBottomRad, Color(0x33F59E0B), u, v, s, currentRadius, canvasCenter, cosX, sinX, cosY, sinY)
    drawTwilightRibbon(goldenBottomRad, blueBottomRad, Color(0x442563EB), u, v, s, currentRadius, canvasCenter, cosX, sinX, cosY, sinY)
}

private fun DrawScope.drawTwilightRibbon(
    alphaTop: Double,
    alphaBottom: Double,
    color: Color,
    u: Point3D,
    v: Point3D,
    s: Point3D,
    currentRadius: Float,
    canvasCenter: Offset,
    cosX: Double,
    sinX: Double,
    cosY: Double,
    sinY: Double,
) {
    val cosTop = cos(alphaTop)
    val sinTop = sin(alphaTop)
    val cosBot = cos(alphaBottom)
    val sinBot = sin(alphaBottom)
    val steps = 90
    val stepAngle = 2.0 * PI / steps

    for (i in 0 until steps) {
        val t1 = i * stepAngle
        val t2 = (i + 1) * stepAngle
        val p1Top = computeRibbonPoint(t1, cosTop, sinTop, u, v, s, currentRadius, cosY, sinY, cosX, sinX)
        val p2Top = computeRibbonPoint(t2, cosTop, sinTop, u, v, s, currentRadius, cosY, sinY, cosX, sinX)
        val p2Bot = computeRibbonPoint(t2, cosBot, sinBot, u, v, s, currentRadius, cosY, sinY, cosX, sinX)
        val p1Bot = computeRibbonPoint(t1, cosBot, sinBot, u, v, s, currentRadius, cosY, sinY, cosX, sinX)
        if (p1Top != null && p2Top != null && p2Bot != null && p1Bot != null) {
            val quadPath =
                Path().apply {
                    moveTo(canvasCenter.x + p1Top.x.toFloat(), canvasCenter.y - p1Top.y.toFloat())
                    lineTo(canvasCenter.x + p2Top.x.toFloat(), canvasCenter.y - p2Top.y.toFloat())
                    lineTo(canvasCenter.x + p2Bot.x.toFloat(), canvasCenter.y - p2Bot.y.toFloat())
                    lineTo(canvasCenter.x + p1Bot.x.toFloat(), canvasCenter.y - p1Bot.y.toFloat())
                    close()
                }
            drawPath(path = quadPath, color = color, style = Fill)
        }
    }
}

private fun computeRibbonPoint(
    theta: Double,
    cosAlpha: Double,
    sinAlpha: Double,
    u: Point3D,
    v: Point3D,
    s: Point3D,
    radius: Float,
    cosY: Double,
    sinY: Double,
    cosX: Double,
    sinX: Double,
): Point3D? {
    val cosT = cos(theta)
    val sinT = sin(theta)
    val x = cosAlpha * (cosT * u.x + sinT * v.x) + sinAlpha * s.x
    val y = cosAlpha * (cosT * u.y + sinT * v.y) + sinAlpha * s.y
    val z = cosAlpha * (cosT * u.z + sinT * v.z) + sinAlpha * s.z
    val p = rotateX(rotateY(Point3D(x * radius, y * radius, z * radius), cosY, sinY), cosX, sinX)
    return if (p.z > 0.0) p else null
}
