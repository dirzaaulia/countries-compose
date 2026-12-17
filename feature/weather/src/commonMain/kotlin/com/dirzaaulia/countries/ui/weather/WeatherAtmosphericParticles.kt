package com.dirzaaulia.countries.ui.weather

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class RainDrop(
    val xRel: Float,
    val speed: Float,
    val length: Float,
    val alpha: Float,
)

internal data class SnowFlake(
    val xRel: Float,
    val speed: Float,
    val radius: Float,
    val seed: Float,
)

internal data class CloudCluster(
    val yRel: Float,
    val speed: Float,
    val baseRadius: Float,
    val alpha: Float,
)

internal data class HeatWave(
    val xRel: Float,
    val speed: Float,
    val phase: Float,
    val height: Float,
)

internal fun DrawScope.drawHeatMirage(
    heatWaves: List<HeatWave>,
    heatWavePath: Path,
    heatProgress: Float,
) {
    val w = size.width
    val h = size.height
    heatWavePath.reset()
    heatWaves.forEach { hw ->
        val baseY = h * 0.95f
        val startX = hw.xRel * w
        heatWavePath.moveTo(startX, baseY)

        val steps = 8
        val stepH = hw.height / steps
        for (s in 1..steps) {
            val progressY = baseY - s * stepH
            val waveOffset = sin(heatProgress * 2 * PI.toFloat() + hw.phase + s * 0.8f) * 6f
            heatWavePath.lineTo(startX + waveOffset, progressY)
        }
    }
    drawPath(
        path = heatWavePath,
        color = Color(0xFFF59E0B).copy(alpha = 0.25f),
        style = Stroke(width = 2.5f, cap = StrokeCap.Round),
    )
}

internal fun DrawScope.drawDriftingClouds(
    clouds: List<CloudCluster>,
    cloudProgress: Float,
) {
    val w = size.width
    val h = size.height
    clouds.forEach { cl ->
        val progress = (cloudProgress * cl.speed) % 1.3f - 0.2f
        val cx = progress * w
        val cy = cl.yRel * h

        drawCircle(
            color = Color(0xFF94A3B8).copy(alpha = cl.alpha),
            radius = cl.baseRadius * 1.5f,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = Color(0xFFE2E8F0).copy(alpha = cl.alpha * 0.8f),
            radius = cl.baseRadius * 1.1f,
            center = Offset(cx + cl.baseRadius * 0.8f, cy - cl.baseRadius * 0.3f),
        )
        drawCircle(
            color = Color(0xFF64748B).copy(alpha = cl.alpha * 0.9f),
            radius = cl.baseRadius * 1.3f,
            center = Offset(cx - cl.baseRadius * 0.7f, cy + cl.baseRadius * 0.2f),
        )
    }
}

internal fun DrawScope.drawRainStreaks(
    rainDrops: List<RainDrop>,
    rainProgress: Float,
) {
    val w = size.width
    val h = size.height
    rainDrops.forEach { drop ->
        val currProgress = (rainProgress * drop.speed + drop.xRel) % 1f
        val startX = drop.xRel * w + currProgress * 15f
        val startY = currProgress * h
        val endX = startX + 5f
        val endY = startY + drop.length

        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = drop.alpha),
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )

        if (currProgress > 0.88f) {
            val splashFrac = (currProgress - 0.88f) / 0.12f
            drawCircle(
                color = Color(0xFF7DD3FC).copy(alpha = (1f - splashFrac) * 0.5f),
                radius = splashFrac * 8f,
                center = Offset(endX, h - 2f),
                style = Stroke(width = 1f),
            )
        }
    }
}

internal fun DrawScope.drawSnowFlakes(
    snowFlakes: List<SnowFlake>,
    snowProgress: Float,
) {
    val w = size.width
    val h = size.height
    snowFlakes.forEach { flake ->
        val currProgress = (snowProgress * flake.speed + flake.seed) % 1f
        val sway = sin(currProgress * 4 * PI.toFloat() + flake.seed) * 14f
        val sx = flake.xRel * w + sway
        val sy = currProgress * h

        drawCircle(
            color = Color(0xFFF8FAFC).copy(alpha = 0.75f),
            radius = flake.radius,
            center = Offset(sx, sy),
        )
    }
}

internal fun DrawScope.drawThunderstormLightning(lightningStrobe: Float) {
    val w = size.width
    val h = size.height
    val flashCycle = (lightningStrobe * 5f) % 1f
    if (flashCycle <= 0.88f) return

    val flashAlpha = ((flashCycle - 0.88f) / 0.12f) * 0.35f
    drawRect(color = Color(0xFF93C5FD).copy(alpha = flashAlpha))

    val boltPath = Path()
    boltPath.moveTo(w * 0.55f, 0f)
    boltPath.lineTo(w * 0.52f, h * 0.3f)
    boltPath.lineTo(w * 0.60f, h * 0.45f)
    boltPath.lineTo(w * 0.48f, h * 0.75f)
    boltPath.lineTo(w * 0.53f, h * 1.0f)

    drawPath(
        path = boltPath,
        color = Color.White.copy(alpha = 0.9f),
        style = Stroke(width = 2.4f, cap = StrokeCap.Round),
    )
    drawPath(
        path = boltPath,
        color = Color(0xFF38BDF8).copy(alpha = 0.45f),
        style = Stroke(width = 6f, cap = StrokeCap.Round),
    )
}

internal fun DrawScope.drawSunCorona(sunPulse: Float) {
    val w = size.width
    val h = size.height
    val sunCenter = Offset(w * 0.88f, h * 0.22f)
    val coronaRadius = 32f * sunPulse

    drawCircle(
        brush =
            Brush.radialGradient(
                colors =
                    listOf(
                        Color(0x55FDE047),
                        Color(0x22F59E0B),
                        Color.Transparent,
                    ),
                center = sunCenter,
                radius = coronaRadius * 2.2f,
            ),
        radius = coronaRadius * 2.2f,
        center = sunCenter,
    )

    for (i in 0 until 8) {
        val angle = (i * (PI / 4) + sunPulse * 0.2).toFloat()
        val r1 = coronaRadius * 0.9f
        val r2 = coronaRadius * 1.5f
        drawLine(
            color = Color(0x66FDE047),
            start = Offset(sunCenter.x + cos(angle) * r1, sunCenter.y + sin(angle) * r1),
            end = Offset(sunCenter.x + cos(angle) * r2, sunCenter.y + sin(angle) * r2),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round,
        )
    }
}
