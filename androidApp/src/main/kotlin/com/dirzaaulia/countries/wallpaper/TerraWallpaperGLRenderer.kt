package com.dirzaaulia.countries.wallpaper

import android.content.Context
import android.opengl.GLSurfaceView
import android.os.SystemClock
import com.dirzaaulia.countries.domain.astronomy.AstronomyMath
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.platform.PlanetGLRenderer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

internal class TerraWallpaperGLRenderer(
    context: Context,
    initialConfig: TerraWallpaperConfig,
) : GLSurfaceView.Renderer {
    private val planetRenderer = PlanetGLRenderer(context)
    private val particlesGL = TerraWallpaperParticlesGL()

    @Volatile private var config: TerraWallpaperConfig = initialConfig

    @Volatile private var swipeOffsetX = 0.5f

    @Volatile private var targetGyroX = 0f

    @Volatile private var targetGyroY = 0f

    private var smoothRotX = 0f
    private var smoothRotY = 0f
    private var driftYaw = 0f
    private var viewportW = 1
    private var viewportH = 1
    private var startTimeMs = SystemClock.elapsedRealtime()
    private var lastFrameMs = startTimeMs
    private var lastAstroUpdateMs = 0L

    init {
        applyPlanetMode(initialConfig.planetId)
        updateAstronomy(force = true)
    }

    fun updateConfig(newConfig: TerraWallpaperConfig) {
        val planetChanged = config.planetId != newConfig.planetId
        config = newConfig
        if (planetChanged) {
            applyPlanetMode(newConfig.planetId)
            updateAstronomy(force = true)
        }
    }

    fun applyLoadedTextures(textures: LoadedPlanetTextures) {
        if (textures.planetId != config.planetId) return
        planetRenderer.setTextures(
            dayBytes = textures.dayBytes,
            nightBytes = textures.nightBytes,
            cloudBytes = textures.cloudBytes,
        )
    }

    fun setSwipeOffset(xOffset: Float) {
        swipeOffsetX = xOffset.coerceIn(0f, 1f)
    }

    fun setGyroTilt(
        pitchDeg: Float,
        rollDeg: Float,
    ) {
        targetGyroX = pitchDeg.coerceIn(-12f, 12f)
        targetGyroY = rollDeg.coerceIn(-16f, 16f)
    }

    override fun onSurfaceCreated(
        gl: GL10?,
        eglConfig: EGLConfig?,
    ) {
        startTimeMs = SystemClock.elapsedRealtime()
        lastFrameMs = startTimeMs
        planetRenderer.onSurfaceCreated(gl, eglConfig)
        particlesGL.initGL()
        updateAstronomy(force = true)
    }

    override fun onSurfaceChanged(
        gl: GL10?,
        width: Int,
        height: Int,
    ) {
        viewportW = width.coerceAtLeast(1)
        viewportH = height.coerceAtLeast(1)
        planetRenderer.onSurfaceChanged(gl, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowMs = SystemClock.elapsedRealtime()
        val dtSec = ((nowMs - lastFrameMs).coerceIn(1L, 100L)) / 1000f
        lastFrameMs = nowMs
        val elapsedSec = (nowMs - startTimeMs) / 1000f

        updateAstronomy(force = false)

        val current = config
        if (current.autoRotateEnabled) {
            driftYaw = (driftYaw + dtSec * 1.4f) % 360f
        }

        val gyroX = if (current.gyroParallaxEnabled) targetGyroX else 0f
        val gyroY = if (current.gyroParallaxEnabled) targetGyroY else 0f
        val swipeYaw = (swipeOffsetX - 0.5f) * 32f

        val baseLat = if (current.planetId == PlanetId.EARTH) -current.city.lat.toFloat() * 0.45f else 0f
        val baseLng = if (current.planetId == PlanetId.EARTH) -current.city.lng.toFloat() else 0f
        val targetRotX = (baseLat + gyroX).coerceIn(-65f, 65f)
        val targetRotY = baseLng + swipeYaw + gyroY + driftYaw

        val lerpFactor = (dtSec * 4.5f).coerceIn(0.05f, 0.35f)
        smoothRotX += (targetRotX - smoothRotX) * lerpFactor
        smoothRotY += (targetRotY - smoothRotY) * lerpFactor

        val zoom =
            when (current.planetId) {
                PlanetId.SATURN -> 0.88f
                else -> 1.04f
            }

        planetRenderer.updateCamera(smoothRotX, smoothRotY, zoom)
        planetRenderer.onDrawFrame(gl)

        val baseRadius = minOf(viewportW, viewportH).toFloat() * 0.38f * zoom
        particlesGL.draw(
            elapsedSec = elapsedSec,
            parallaxX = (swipeOffsetX - 0.5f) * -0.14f - (gyroY * 0.004f),
            parallaxY = gyroX * 0.004f,
            planetRadiusPx = baseRadius,
            viewportW = viewportW,
            viewportH = viewportH,
            weatherCode = current.weatherCode,
            showWeatherFx = current.weatherFxEnabled,
            isEarth = current.planetId == PlanetId.EARTH,
            isReykjavik = current.city.id == "reykjavik",
        )
    }

    private fun applyPlanetMode(planetId: PlanetId) {
        when (planetId) {
            PlanetId.EARTH -> {
                planetRenderer.setPlanetType(0f)
                planetRenderer.setIsMoon(false)
                planetRenderer.setIsMars(false)
            }
            PlanetId.MOON -> {
                planetRenderer.setPlanetType(1f)
                planetRenderer.setIsMoon(true)
            }
            PlanetId.MARS -> {
                planetRenderer.setPlanetType(2f)
                planetRenderer.setIsMars(true)
            }
            PlanetId.SATURN -> {
                planetRenderer.setPlanetType(6f)
                planetRenderer.setIsMoon(false)
                planetRenderer.setIsMars(false)
            }
            else -> {
                planetRenderer.setPlanetType(0f)
                planetRenderer.setIsMoon(false)
                planetRenderer.setIsMars(false)
            }
        }
    }

    private fun updateAstronomy(force: Boolean) {
        val nowMs = SystemClock.elapsedRealtime()
        if (!force && nowMs - lastAstroUpdateMs < 30_000L) return
        lastAstroUpdateMs = nowMs

        val epoch = System.currentTimeMillis()
        when (config.planetId) {
            PlanetId.MOON -> {
                val info = AstronomyMath.calculateMoonInfo(epoch)
                planetRenderer.setMoonOrientation(
                    phaseAngle = info.phaseAngle,
                    subsolarLatitude = info.subsolarLatitude,
                    librationLatitude = info.librationLatitude,
                    librationLongitude = info.librationLongitude,
                )
            }
            else -> {
                planetRenderer.setSunPosition(AstronomyMath.calculateSunPosition(epoch))
            }
        }
    }
}
