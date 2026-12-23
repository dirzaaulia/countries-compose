package com.dirzaaulia.countries.wallpaper

import android.content.Context
import android.opengl.GLSurfaceView
import android.os.SystemClock
import com.dirzaaulia.countries.domain.astronomy.AstronomyMath
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.platform.PlanetGLRenderer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.pow

internal class TerraWallpaperGLRenderer(
    context: Context,
    initialConfig: TerraWallpaperConfig,
) : GLSurfaceView.Renderer {
    private val planetRenderer = PlanetGLRenderer(context)
    private val spaceGL = TerraWallpaperSpaceGL()
    private val atmosphereGL = TerraWallpaperAtmosphereGL()
    private val textOverlayGL = TerraWallpaperTextOverlayGL()

    @Volatile private var config: TerraWallpaperConfig = initialConfig

    @Volatile private var swipeOffsetX = 0.5f

    @Volatile private var targetGyroX = 0f

    @Volatile private var targetGyroY = 0f

    @Volatile private var wakeStartMs = 0L

    private var rotX = 0f
    private var rotY = 0f
    private var velX = 0f
    private var velY = 0f
    private var gyroSmoothX = 0f
    private var gyroSmoothY = 0f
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

    fun onVisibilityWake() {
        wakeStartMs = SystemClock.elapsedRealtime()
        lastFrameMs = wakeStartMs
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
        wakeStartMs = startTimeMs
        planetRenderer.onSurfaceCreated(gl, eglConfig)
        spaceGL.initGL()
        atmosphereGL.initGL()
        textOverlayGL.initGL()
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
        val dtSec = ((nowMs - lastFrameMs).coerceIn(1L, 64L)) / 1000f
        lastFrameMs = nowMs
        val elapsedSec = (nowMs - startTimeMs) / 1000f
        val current = config

        val goalGyroX = if (current.gyroParallaxEnabled) targetGyroX else 0f
        val goalGyroY = if (current.gyroParallaxEnabled) targetGyroY else 0f
        val gyroLerp = (dtSec * 6.5f).coerceIn(0.05f, 0.35f)
        gyroSmoothX += (goalGyroX - gyroSmoothX) * gyroLerp
        gyroSmoothY += (goalGyroY - gyroSmoothY) * gyroLerp

        if (current.mode == WallpaperMode.ATMOSPHERE) {
            renderAtmosphereMode(elapsedSec, current)
        } else {
            renderCelestialMode(gl, nowMs, dtSec, elapsedSec, current)
        }
    }

    private fun renderAtmosphereMode(
        elapsedSec: Float,
        current: TerraWallpaperConfig,
    ) {
        atmosphereGL.draw(
            elapsedSec = elapsedSec,
            viewportW = viewportW,
            viewportH = viewportH,
            gyroX = gyroSmoothX,
            gyroY = gyroSmoothY,
            weatherCode = current.effectiveWeatherCode,
            utcOffsetMinutes = TerraWallpaperPrefs.resolveUtcOffsetMinutes(current.city),
            hourOverride = current.effectiveHourOverride,
        )
        textOverlayGL.draw(
            config = current,
            viewportW = viewportW,
            viewportH = viewportH,
        )
    }

    private fun renderCelestialMode(
        gl: GL10?,
        nowMs: Long,
        dtSec: Float,
        elapsedSec: Float,
        current: TerraWallpaperConfig,
    ) {
        updateAstronomy(force = false)
        if (current.autoRotateEnabled) {
            driftYaw = (driftYaw + dtSec * 1.25f) % 360f
        }

        val swipeYaw = (swipeOffsetX - 0.5f) * 34f
        val baseLat = if (current.planetId == PlanetId.EARTH) -current.city.lat.toFloat() * 0.45f else 0f
        val baseLng = if (current.planetId == PlanetId.EARTH) -current.city.lng.toFloat() else 0f
        val targetX = (baseLat + gyroSmoothX).coerceIn(-65f, 65f)
        val targetY = baseLng + swipeYaw + gyroSmoothY + driftYaw
        stepSpringCamera(targetX, targetY, dtSec)

        val wakeFrac = ((nowMs - wakeStartMs).coerceIn(0L, 550L)) / 550f
        val wakeScale = 0.94f + 0.06f * (1f - (1f - wakeFrac).pow(3))
        val baseZoom = if (current.planetId == PlanetId.SATURN) 0.88f else 1.04f
        val zoom = baseZoom * wakeScale

        spaceGL.drawBackground(
            elapsedSec = elapsedSec,
            parallaxX = (swipeOffsetX - 0.5f) * -0.18f - (gyroSmoothY * 0.005f),
            parallaxY = gyroSmoothX * 0.005f,
            zoom = wakeScale,
            viewportW = viewportW,
            viewportH = viewportH,
        )
        planetRenderer.updateCamera(rotX, rotY, zoom)
        planetRenderer.onDrawFrame(gl)
    }

    private fun stepSpringCamera(
        targetX: Float,
        targetY: Float,
        dtSec: Float,
    ) {
        val omega = 7.2f
        val k = omega * omega
        val d = 2f * omega
        val ax = (targetX - rotX) * k - velX * d
        val ay = (targetY - rotY) * k - velY * d
        velX += ax * dtSec
        velY += ay * dtSec
        rotX += velX * dtSec
        rotY += velY * dtSec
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
        if (config.planetId == PlanetId.MOON) {
            val info = AstronomyMath.calculateMoonInfo(epoch)
            planetRenderer.setMoonOrientation(
                phaseAngle = info.phaseAngle,
                subsolarLatitude = info.subsolarLatitude,
                librationLatitude = info.librationLatitude,
                librationLongitude = info.librationLongitude,
            )
        } else {
            planetRenderer.setSunPosition(AstronomyMath.calculateSunPosition(epoch))
        }
    }
}
