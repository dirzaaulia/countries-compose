package com.dirzaaulia.countries.platform

import android.graphics.PixelFormat
import android.opengl.GLSurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.dirzaaulia.countries.data.solarsystem.PlanetTextureProvider
import com.dirzaaulia.countries.domain.astronomy.SunPosition
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun PlanetId.toShaderPlanetType(): Float =
    when (this) {
        PlanetId.EARTH -> 0f
        PlanetId.MOON -> 1f
        PlanetId.MARS -> 2f
        PlanetId.MERCURY -> 3f
        PlanetId.VENUS -> 4f
        PlanetId.JUPITER -> 5f
        PlanetId.SATURN -> 6f
        PlanetId.URANUS -> 7f
        PlanetId.NEPTUNE -> 8f
        else -> 1f
    }

@Composable
internal fun PlanetGLSurfaceHost(
    state: GlobeState,
    isPageActive: Boolean,
    modifier: Modifier,
    sunPosition: SunPosition? = null,
    onCreateRenderer: (PlanetGLRenderer) -> Unit,
    onSyncState: (PlanetGLRenderer) -> Unit,
    loadTextures: suspend (PlanetGLRenderer) -> Boolean,
    textureKey: Any? = Unit,
    onTextureLoaded: () -> Unit,
) {
    var renderer by remember { mutableStateOf<PlanetGLRenderer?>(null) }
    var surfaceView by remember { mutableStateOf<GLSurfaceView?>(null) }

    LaunchedEffect(state.rotationX, state.rotationY, state.zoom, sunPosition) {
        val r = renderer ?: return@LaunchedEffect
        r.updateCamera(state.rotationX, state.rotationY, state.zoom)
        sunPosition?.let { r.setSunPosition(it) }
        onSyncState(r)
        surfaceView?.requestRender()
    }

    LaunchedEffect(isPageActive) {
        val sv = surfaceView ?: return@LaunchedEffect
        if (isPageActive) {
            sv.onResume()
            sv.requestRender()
        } else {
            sv.onPause()
        }
    }

    LaunchedEffect(renderer, textureKey) {
        val r = renderer ?: return@LaunchedEffect
        val loaded = withContext(Dispatchers.Default) { loadTextures(r) }
        if (loaded) {
            surfaceView?.requestRender()
            onTextureLoaded()
        }
    }

    AndroidView(
        factory = { ctx ->
            GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                holder.setFormat(PixelFormat.TRANSLUCENT)
                setZOrderMediaOverlay(true)
                preserveEGLContextOnPause = true
                val glRenderer = PlanetGLRenderer(ctx).apply(onCreateRenderer)
                setRenderer(glRenderer)
                renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
                renderer = glRenderer
                surfaceView = this
            }
        },
        update = { sv ->
            renderer?.let(onSyncState)
            sv.requestRender()
        },
        modifier = modifier,
    )
}

internal suspend fun loadEarthTextures(renderer: PlanetGLRenderer): Boolean {
    val dayBytes = PlanetTextureProvider.getOrFetchTexture(PlanetId.EARTH) ?: return false
    val nightBytes = PlanetTextureProvider.getOrFetchEarthNightTexture()
    val cloudBytes = PlanetTextureProvider.getOrFetchEarthCloudTexture()
    renderer.setIsMoon(false)
    renderer.setTextures(dayBytes, nightBytes ?: dayBytes, cloudBytes ?: dayBytes)
    return true
}

internal suspend fun loadSinglePlanetTexture(
    planetId: PlanetId,
    renderer: PlanetGLRenderer,
): Boolean {
    val bytes = PlanetTextureProvider.getOrFetchTexture(planetId) ?: return false
    when (planetId) {
        PlanetId.MOON -> renderer.setIsMoon(true)
        PlanetId.MARS -> renderer.setIsMars(true)
        else -> renderer.setPlanetType(planetId.toShaderPlanetType())
    }
    renderer.setTextures(bytes)
    return true
}
