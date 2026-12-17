package com.dirzaaulia.countries.platform

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.dirzaaulia.countries.domain.globe.GlobeState

@Composable
internal fun WasmPlanetCanvasHost(
    state: GlobeState,
    isPageActive: Boolean,
    modifier: Modifier,
    onTextureLoaded: () -> Unit,
    haloColors: List<Color>,
    haloRadiusMultiplier: Float,
    rimColor: Color,
    rimStrokeWidth: Float,
    applyPlanetState: () -> Unit,
    vararg effectKeys: Any?,
) {
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        PlanetWebGLRenderer.ensureInitialized(scope)
        onTextureLoaded()
    }

    DisposableEffect(isPageActive) {
        PlanetWebGLRenderer.setVisible(isPageActive)
        onDispose {
            PlanetWebGLRenderer.setVisible(false)
        }
    }

    LaunchedEffect(
        state.rotationX,
        state.rotationY,
        state.zoom,
        isPageActive,
        *effectKeys,
    ) {
        if (isPageActive) {
            applyPlanetState()
            PlanetWebGLRenderer.updateCamera(state.rotationX, state.rotationY, state.zoom)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasCenter = center
        val baseRadius = minOf(size.width, size.height) * 0.38f
        val currentRadius = baseRadius * state.zoom

        if (isPageActive) {
            applyPlanetState()
            PlanetWebGLRenderer.updateCamera(state.rotationX, state.rotationY, state.zoom)
            PlanetWebGLRenderer.render(size.width.toInt(), size.height.toInt())
        }

        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = haloColors,
                    center = canvasCenter,
                    radius = currentRadius * haloRadiusMultiplier,
                ),
            radius = currentRadius * haloRadiusMultiplier,
            center = canvasCenter,
        )

        drawCircle(
            color = rimColor,
            radius = currentRadius,
            center = canvasCenter,
            style = Stroke(width = rimStrokeWidth),
        )
    }
}
