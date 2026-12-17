package com.dirzaaulia.countries.ui.weather

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WeatherAtmosphericOverlay(
    weatherCode: Int?,
    tempC: Double?,
    modifier: Modifier = Modifier,
    isActive: Boolean = true,
) {
    if (!isActive) return

    // Single unified master clock eliminates 6 concurrent Compose transitions
    val transition = rememberInfiniteTransition(label = "weatherMaster")
    val masterProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(25200, easing = LinearEasing)),
        label = "weatherMasterClock",
    )

    val rainProgress = (masterProgress * 28f) % 1f
    val snowProgress = (masterProgress * 6.3f) % 1f
    val cloudProgress = (masterProgress * 1.8f) % 1f
    val heatProgress = (masterProgress * 14f) % 1f
    val sunPulse = 0.85f + 0.30f * ((sin(masterProgress * 10.5 * 2 * PI).toFloat() * 0.5f) + 0.5f)
    val lightningStrobe = (masterProgress * 7.875f) % 1f

    val rainDrops =
        remember {
            val rng = Random(42)
            List(32) {
                RainDrop(
                    xRel = rng.nextFloat(),
                    speed = 0.7f + rng.nextFloat() * 0.6f,
                    length = 14f + rng.nextFloat() * 12f,
                    alpha = 0.35f + rng.nextFloat() * 0.45f,
                )
            }
        }

    val snowFlakes =
        remember {
            val rng = Random(1337)
            List(28) {
                SnowFlake(
                    xRel = rng.nextFloat(),
                    speed = 0.4f + rng.nextFloat() * 0.6f,
                    radius = 2.0f + rng.nextFloat() * 2.8f,
                    seed = rng.nextFloat() * 10f,
                )
            }
        }

    val clouds =
        remember {
            listOf(
                CloudCluster(yRel = 0.25f, speed = 0.6f, baseRadius = 24f, alpha = 0.18f),
                CloudCluster(yRel = 0.45f, speed = 1.0f, baseRadius = 32f, alpha = 0.24f),
                CloudCluster(yRel = 0.65f, speed = 1.3f, baseRadius = 28f, alpha = 0.16f),
            )
        }

    val heatWaves =
        remember {
            val rng = Random(999)
            List(14) {
                HeatWave(
                    xRel = it / 14f + rng.nextFloat() * 0.05f,
                    speed = 0.8f + rng.nextFloat() * 0.4f,
                    phase = rng.nextFloat() * 2f * PI.toFloat(),
                    height = 35f + rng.nextFloat() * 25f,
                )
            }
        }

    val isHeatWave = (tempC != null && tempC >= 32.0)
    val isThunder = weatherCode in listOf(95, 96, 99)
    val isRain = weatherCode in listOf(51, 53, 55, 61, 63, 65, 66, 67, 80, 81, 82) || isThunder
    val isSnow = weatherCode in listOf(71, 73, 75, 77, 85, 86)
    val isCloudy = weatherCode in listOf(1, 2, 3, 45, 48)
    val heatWavePath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (isHeatWave) drawHeatMirage(heatWaves, heatWavePath, heatProgress)
        if (isCloudy || isRain || isThunder) drawDriftingClouds(clouds, cloudProgress)
        if (isRain) drawRainStreaks(rainDrops, rainProgress)
        if (isSnow) drawSnowFlakes(snowFlakes, snowProgress)
        if (isThunder) drawThunderstormLightning(lightningStrobe)
        if (weatherCode == 0 || (weatherCode == null && !isRain && !isSnow)) drawSunCorona(sunPulse)
    }
}
