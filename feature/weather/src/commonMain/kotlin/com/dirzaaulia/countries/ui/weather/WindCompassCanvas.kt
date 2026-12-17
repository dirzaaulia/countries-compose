package com.dirzaaulia.countries.ui.weather

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WindCompassCanvas(
    degrees: Double,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = (minOf(size.width, size.height) / 2f) - 6f

        drawCircle(
            color = Color(0x3338BDF8),
            radius = r,
            style = Stroke(width = 2f),
        )

        listOf(0.0, 90.0, 180.0, 270.0).forEach { deg ->
            val rad = deg * (PI / 180.0)
            val start = Offset(cx + (r - 8f) * sin(rad).toFloat(), cy - (r - 8f) * cos(rad).toFloat())
            val end = Offset(cx + r * sin(rad).toFloat(), cy - r * cos(rad).toFloat())
            drawLine(color = Color(0xFF94A3B8), start = start, end = end, strokeWidth = 2f)
        }

        val rad = degrees * (PI / 180.0)
        val needleLen = r - 12f
        val needleHead = Offset(cx + needleLen * sin(rad).toFloat(), cy - needleLen * cos(rad).toFloat())
        val needleTail = Offset(cx - (needleLen * 0.4f) * sin(rad).toFloat(), cy + (needleLen * 0.4f) * cos(rad).toFloat())

        drawLine(color = Color(0xFFEF4444), start = Offset(cx, cy), end = needleHead, strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(color = Color(0xFF64748B), start = Offset(cx, cy), end = needleTail, strokeWidth = 2f, cap = StrokeCap.Round)
        drawCircle(color = Color(0xFF38BDF8), radius = 4f, center = Offset(cx, cy))
    }
}
