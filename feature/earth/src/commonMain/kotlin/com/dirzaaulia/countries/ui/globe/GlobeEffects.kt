package com.dirzaaulia.countries.ui.globe

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.dirzaaulia.countries.domain.astronomy.AstronomyMath
import com.dirzaaulia.countries.domain.country.LatLng
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.solarsystem.PlanetId

internal data class GlobeAnimationValues(
    val strobeAlpha: Float,
    val starTwinkle: Float,
    val beaconPulse: Float,
    val auroraWaveProgress: Float,
    val planeProgress: Float,
)

@Composable
internal fun rememberGlobeAnimations(
    isSheetOpen: Boolean,
    isPageActive: Boolean,
    showAurora: Boolean,
    isSupersonic: Boolean,
    quizTargetCountryId: String?,
    flightRoute: List<LatLng>?,
): GlobeAnimationValues {
    val infiniteTransition = rememberInfiniteTransition(label = "globeTransitions")
    val strobeAlpha by if (!isSheetOpen && isPageActive) {
        infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.75f,
            animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "alpha",
        )
    } else {
        remember { mutableStateOf(0.5f) }
    }
    val starTwinkle by if (!isSheetOpen && isPageActive) {
        infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Reverse),
            label = "starTwinkle",
        )
    } else {
        remember { mutableStateOf(0.7f) }
    }
    val beaconPulse by if (!isSheetOpen && isPageActive && (quizTargetCountryId != null || flightRoute != null)) {
        infiniteTransition.animateFloat(
            initialValue = 4f,
            targetValue = 14f,
            animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "beaconPulse",
        )
    } else {
        remember { mutableStateOf(8f) }
    }
    val auroraWaveProgress by if (!isSheetOpen && isPageActive && showAurora) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
            label = "auroraWave",
        )
    } else {
        remember { mutableStateOf(0f) }
    }
    val flightDuration = if (isSupersonic) 5500 else 14000
    // key(isSupersonic) ensures the infiniteTransition is re-created immediately when speed mode changes.
    val planeProgress by if (!isSheetOpen && flightRoute != null) {
        key(isSupersonic) {
            rememberInfiniteTransition(label = "flightPlane${if (isSupersonic) "SST" else "Sub"}").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(flightDuration, easing = LinearEasing)),
                label = "flightPlane",
            )
        }
    } else {
        remember { mutableStateOf(0f) }
    }

    return GlobeAnimationValues(
        strobeAlpha = strobeAlpha,
        starTwinkle = starTwinkle,
        beaconPulse = beaconPulse,
        auroraWaveProgress = auroraWaveProgress,
        planeProgress = planeProgress,
    )
}

@Composable
internal fun GlobeTimeMachineEffect(
    currentUtcTimeMillis: Long,
    showTimeMachine: Boolean,
    state: GlobeState,
) {
    LaunchedEffect(currentUtcTimeMillis, showTimeMachine, state.isDragging) {
        if (showTimeMachine && !state.isDragging) {
            val earthRot = AstronomyMath.calculatePlanetRotationAngle(PlanetId.EARTH, currentUtcTimeMillis).toFloat()
            state.snapTo(state.rotationX, earthRot, state.zoom)
        }
    }
}
