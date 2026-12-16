package com.dirzaaulia.countries.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.dirzaaulia.countries.domain.astronomy.SunPosition
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.solarsystem.PlanetId

@Composable
actual fun Globe3DPlatformView(
    state: GlobeState,
    sunPosition: SunPosition,
    isPageActive: Boolean,
    modifier: Modifier,
    onTextureLoaded: () -> Unit,
) {
    PlanetGLSurfaceHost(
        state = state,
        isPageActive = isPageActive,
        modifier = modifier,
        sunPosition = sunPosition,
        onCreateRenderer = { renderer ->
            renderer.setIsMoon(false)
            renderer.setSunPosition(sunPosition)
        },
        onSyncState = {},
        loadTextures = { renderer -> loadEarthTextures(renderer) },
        onTextureLoaded = onTextureLoaded,
    )
}

@Composable
actual fun Moon3DPlatformView(
    state: GlobeState,
    phaseAngle: Double,
    subsolarLatitude: Double,
    librationLatitude: Double,
    librationLongitude: Double,
    isPageActive: Boolean,
    modifier: Modifier,
    onTextureLoaded: () -> Unit,
) {
    PlanetGLSurfaceHost(
        state = state,
        isPageActive = isPageActive,
        modifier = modifier,
        sunPosition = null,
        onCreateRenderer = { renderer ->
            renderer.setIsMoon(true)
            renderer.setMoonOrientation(phaseAngle, subsolarLatitude, librationLatitude, librationLongitude)
        },
        onSyncState = { renderer ->
            renderer.setMoonOrientation(phaseAngle, subsolarLatitude, librationLatitude, librationLongitude)
        },
        loadTextures = { renderer -> loadSinglePlanetTexture(PlanetId.MOON, renderer) },
        textureKey = Triple(phaseAngle, subsolarLatitude, librationLongitude),
        onTextureLoaded = onTextureLoaded,
    )
}

@Composable
actual fun Mars3DPlatformView(
    state: GlobeState,
    sunPosition: SunPosition,
    isPageActive: Boolean,
    modifier: Modifier,
    onTextureLoaded: () -> Unit,
) {
    PlanetGLSurfaceHost(
        state = state,
        isPageActive = isPageActive,
        modifier = modifier,
        sunPosition = sunPosition,
        onCreateRenderer = { renderer ->
            renderer.setIsMars(true)
            renderer.setSunPosition(sunPosition)
        },
        onSyncState = {},
        loadTextures = { renderer -> loadSinglePlanetTexture(PlanetId.MARS, renderer) },
        onTextureLoaded = onTextureLoaded,
    )
}

@Composable
actual fun Planet3DPlatformView(
    planetId: PlanetId,
    state: GlobeState,
    sunPosition: SunPosition,
    isPageActive: Boolean,
    modifier: Modifier,
    onTextureLoaded: () -> Unit,
) {
    when (planetId) {
        PlanetId.EARTH -> Globe3DPlatformView(state, sunPosition, isPageActive, modifier, onTextureLoaded)
        PlanetId.MOON -> Moon3DPlatformView(state = state, isPageActive = isPageActive, modifier = modifier, onTextureLoaded = onTextureLoaded)
        PlanetId.MARS -> Mars3DPlatformView(state, sunPosition, isPageActive, modifier, onTextureLoaded = onTextureLoaded)
        else -> {
            val planetTypeFloat = remember(planetId) { planetId.toShaderPlanetType() }
            PlanetGLSurfaceHost(
                state = state,
                isPageActive = isPageActive,
                modifier = modifier,
                sunPosition = sunPosition,
                onCreateRenderer = { renderer ->
                    renderer.setPlanetType(planetTypeFloat)
                    renderer.setSunPosition(sunPosition)
                },
                onSyncState = {},
                loadTextures = { renderer -> loadSinglePlanetTexture(planetId, renderer) },
                textureKey = planetId,
                onTextureLoaded = onTextureLoaded,
            )
        }
    }
}
