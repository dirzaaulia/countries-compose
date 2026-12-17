package com.dirzaaulia.countries.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.dirzaaulia.countries.domain.astronomy.SunPosition
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.solarsystem.PlanetId

private val EarthHaloColors =
    listOf(
        Color(0xFF3892FF).copy(alpha = 0.30f),
        Color(0xFF1E60CC).copy(alpha = 0.16f),
        Color(0xFF0F3277).copy(alpha = 0.05f),
        Color.Transparent,
    )

private val MoonHaloColors =
    listOf(
        Color(0x30F1F5F9),
        Color(0x12CBD5E1),
        Color(0x0494A3B8),
        Color.Transparent,
    )

private val MarsHaloColors =
    listOf(
        Color(0x30E67E22),
        Color(0x15D35400),
        Color(0x04873600),
        Color.Transparent,
    )

/**
 * Web/WASM implementation of Globe3DPlatformView.
 */
@Composable
actual fun Globe3DPlatformView(
    state: GlobeState,
    sunPosition: SunPosition,
    isPageActive: Boolean,
    modifier: Modifier,
    onTextureLoaded: () -> Unit,
) {
    WasmPlanetCanvasHost(
        state = state,
        isPageActive = isPageActive,
        modifier = modifier,
        onTextureLoaded = onTextureLoaded,
        haloColors = EarthHaloColors,
        haloRadiusMultiplier = 1.18f,
        rimColor = Color(0xFF64B5F6).copy(alpha = 0.40f),
        rimStrokeWidth = 1.5f,
        applyPlanetState = {
            PlanetWebGLRenderer.setPlanetMode(planetType = 0.0f, isMoon = false)
            PlanetWebGLRenderer.setSunPosition(sunPosition)
        },
        sunPosition,
    )
}

/**
 * Web/WASM implementation of Moon3DPlatformView.
 */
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
    WasmPlanetCanvasHost(
        state = state,
        isPageActive = isPageActive,
        modifier = modifier,
        onTextureLoaded = onTextureLoaded,
        haloColors = MoonHaloColors,
        haloRadiusMultiplier = 1.25f,
        rimColor = Color(0x55E2E8F0),
        rimStrokeWidth = 1.2f,
        applyPlanetState = {
            PlanetWebGLRenderer.setPlanetMode(
                planetType = 1.0f,
                isMoon = true,
                phaseAngle = phaseAngle,
                subsolarLatitude = subsolarLatitude,
                librationLatitude = librationLatitude,
                librationLongitude = librationLongitude,
            )
        },
        phaseAngle,
        subsolarLatitude,
        librationLatitude,
        librationLongitude,
    )
}

/**
 * Web/WASM implementation of Mars3DPlatformView.
 */
@Composable
actual fun Mars3DPlatformView(
    state: GlobeState,
    sunPosition: SunPosition,
    isPageActive: Boolean,
    modifier: Modifier,
    onTextureLoaded: () -> Unit,
) {
    WasmPlanetCanvasHost(
        state = state,
        isPageActive = isPageActive,
        modifier = modifier,
        onTextureLoaded = onTextureLoaded,
        haloColors = MarsHaloColors,
        haloRadiusMultiplier = 1.25f,
        rimColor = Color(0x66E67E22),
        rimStrokeWidth = 1.2f,
        applyPlanetState = {
            PlanetWebGLRenderer.setPlanetMode(
                planetType = 2.0f,
                isMoon = false,
                isMars = true,
            )
            PlanetWebGLRenderer.setSunPosition(sunPosition)
        },
        sunPosition,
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
        PlanetId.MOON -> MoonPlanetViewWasm(planetId, state, sunPosition, isPageActive, modifier)
        PlanetId.MARS -> Mars3DPlatformView(state, sunPosition, isPageActive, modifier, onTextureLoaded)
        else -> GenericPlanetViewWasm(planetId, state, sunPosition, isPageActive, modifier)
    }
}
