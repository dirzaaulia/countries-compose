package com.dirzaaulia.countries.ui.moon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.domain.globe.toRadians
import com.dirzaaulia.countries.domain.moon.ALL_LUNAR_LANDMARKS
import com.dirzaaulia.countries.domain.moon.LunarLandmark
import com.dirzaaulia.countries.domain.moon.LunarLandmarkType
import com.dirzaaulia.countries.ui.solarsystem.drawDeepSpaceStarfield
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun MoonOverlayCanvas(
    state: GlobeState,
    librationLatitude: Double,
    librationLongitude: Double,
    starTwinkle: Float,
    selectedCategory: LunarLandmarkType?,
    selectedLandmark: LunarLandmark?,
    onLandmarkSelected: (LunarLandmark?) -> Unit,
    modifier: Modifier = Modifier,
    sensitivity: Float = 0.38f,
) {
    val scope = rememberCoroutineScope()
    val currentOnLandmarkSelected = rememberUpdatedState(onLandmarkSelected)
    val currentSensitivity = rememberUpdatedState(sensitivity)
    val density = LocalDensity.current

    val visibleLandmarks =
        if (selectedCategory == null) {
            ALL_LUNAR_LANDMARKS
        } else {
            ALL_LUNAR_LANDMARKS.filter { it.type == selectedCategory }
        }

    Canvas(
        modifier =
            modifier
                .fillMaxSize()
                .pointerInput(librationLatitude, librationLongitude, selectedCategory) {
                    val hitRadiusPx = with(density) { 40.dp.toPx() }
                    detectTapGestures { offset ->
                        handleMoonTap(
                            offset = offset,
                            canvasSize = size,
                            state = state,
                            librationLatitude = librationLatitude,
                            librationLongitude = librationLongitude,
                            landmarks = visibleLandmarks,
                            hitRadiusPx = hitRadiusPx,
                            onLandmarkSelected = currentOnLandmarkSelected.value,
                        )
                    }
                }.pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        scope.launch {
                            state.stopAnimations()
                            val pitchSens = 0.35f / state.zoom
                            val yawSens = 0.45f / state.zoom
                            val newY = (state.rotationY - pan.x * yawSens) % 360f
                            val newX = (state.rotationX - pan.y * pitchSens).coerceIn(-89f, 89f)
                            val newZoom = if (zoomChange != 1.0f) state.zoom * zoomChange else null
                            state.snapTo(newX, newY, newZoom)
                        }
                    }
                },
    ) {
        val baseRadius = minOf(size.width, size.height) * 0.38f
        val currentRadius = baseRadius * state.zoom
        val moonR2 = currentRadius * currentRadius

        drawDeepSpaceStarfield(
            starTwinkle = starTwinkle,
            occludeR2 = moonR2,
            canvasCenter = center,
            canvasSize = size,
            cameraYaw = state.rotationY,
            cameraPitch = state.rotationX,
        )

        drawLandmarkBeacons(
            state = state,
            librationLatitude = librationLatitude,
            librationLongitude = librationLongitude,
            currentRadius = currentRadius.toDouble(),
            starTwinkle = starTwinkle,
            landmarks = visibleLandmarks,
            selectedLandmark = selectedLandmark,
        )
    }
}

private fun handleMoonTap(
    offset: Offset,
    canvasSize: IntSize,
    state: GlobeState,
    librationLatitude: Double,
    librationLongitude: Double,
    landmarks: List<LunarLandmark>,
    hitRadiusPx: Float,
    onLandmarkSelected: (LunarLandmark?) -> Unit,
) {
    val canvasCenter = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
    val baseRadius = minOf(canvasSize.width, canvasSize.height) * 0.38f
    val currentRadius = baseRadius * state.zoom
    val maxRadius = (currentRadius + hitRadiusPx).toDouble()
    val dx = (offset.x - canvasCenter.x).toDouble()
    val dy = (offset.y - canvasCenter.y).toDouble()
    val d2 = dx * dx + dy * dy

    if (d2 > maxRadius * maxRadius) {
        onLandmarkSelected(null)
        return
    }

    val effectiveRotX = state.rotationX.toDouble() + librationLatitude
    val effectiveRotY = state.rotationY.toDouble() + librationLongitude
    val cosX = cos(effectiveRotX.toRadians)
    val sinX = sin(effectiveRotX.toRadians)
    val cosY = cos(effectiveRotY.toRadians)
    val sinY = sin(effectiveRotY.toRadians)

    var tappedLandmark: LunarLandmark? = null
    var minDistance = Double.MAX_VALUE

    landmarks.forEach { landmark ->
        var p = latLngToCartesian(landmark.lat, landmark.lng, currentRadius.toDouble())
        p = rotateY(p, cosY, sinY)
        p = rotateX(p, cosX, sinX)
        if (p.z > 0.0) {
            val sx = canvasCenter.x + p.x.toFloat()
            val sy = canvasCenter.y - p.y.toFloat()
            val dist = (offset.x - sx).pow(2) + (offset.y - sy).pow(2)
            if (dist < hitRadiusPx * hitRadiusPx && dist < minDistance) {
                minDistance = dist.toDouble()
                tappedLandmark = landmark
            }
        }
    }
    onLandmarkSelected(tappedLandmark)
}

private fun DrawScope.drawLandmarkBeacons(
    state: GlobeState,
    librationLatitude: Double,
    librationLongitude: Double,
    currentRadius: Double,
    starTwinkle: Float,
    landmarks: List<LunarLandmark>,
    selectedLandmark: LunarLandmark?,
) {
    val canvasCenter = center
    val effectiveRotX = state.rotationX.toDouble() + librationLatitude
    val effectiveRotY = state.rotationY.toDouble() + librationLongitude
    val cosX = cos(effectiveRotX.toRadians)
    val sinX = sin(effectiveRotX.toRadians)
    val cosY = cos(effectiveRotY.toRadians)
    val sinY = sin(effectiveRotY.toRadians)

    landmarks.forEach { landmark ->
        var p = latLngToCartesian(landmark.lat, landmark.lng, currentRadius)
        p = rotateY(p, cosY, sinY)
        p = rotateX(p, cosX, sinX)
        if (p.z > 0.0) {
            val ax = canvasCenter.x + p.x.toFloat()
            val ay = canvasCenter.y - p.y.toFloat()
            val isSelected = selectedLandmark?.id == landmark.id

            drawLunarLandmarkBeacon(
                center = Offset(ax, ay),
                isSelected = isSelected,
                starTwinkle = starTwinkle,
                type = landmark.type,
            )
        }
    }
}
