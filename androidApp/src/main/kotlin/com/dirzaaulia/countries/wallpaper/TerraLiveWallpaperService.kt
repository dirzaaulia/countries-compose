package com.dirzaaulia.countries.wallpaper

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.opengl.GLSurfaceView
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.dirzaaulia.countries.platform.platformApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class TerraLiveWallpaperService : WallpaperService() {
    override fun onCreate() {
        super.onCreate()
        platformApplicationContext = applicationContext
    }

    override fun onCreateEngine(): Engine = TerraWallpaperEngine()

    private inner class TerraWallpaperEngine :
        Engine(),
        SensorEventListener,
        SharedPreferences.OnSharedPreferenceChangeListener {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private val sensorManager: SensorManager? by lazy {
            getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        }
        private val rotationSensor: Sensor? by lazy {
            sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
                ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        }
        private val rotationMatrix = FloatArray(9)
        private val orientationAngles = FloatArray(3)

        private var glSurfaceView: WallpaperGLSurfaceView? = null
        private var renderer: TerraWallpaperGLRenderer? = null
        private var activeConfig: TerraWallpaperConfig = TerraWallpaperPrefs.load(applicationContext)
        private var lastLoadedPlanet = activeConfig.planetId
        private var isVisibleEngine = false

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            platformApplicationContext = applicationContext
            val config = TerraWallpaperPrefs.load(applicationContext)
            activeConfig = config
            lastLoadedPlanet = config.planetId

            val wallRenderer = TerraWallpaperGLRenderer(applicationContext, config)
            renderer = wallRenderer
            glSurfaceView =
                WallpaperGLSurfaceView(applicationContext).apply {
                    setEGLContextClientVersion(2)
                    preserveEGLContextOnPause = true
                    setRenderer(wallRenderer)
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    onPause()
                }
            TerraWallpaperPrefs.prefs(applicationContext).registerOnSharedPreferenceChangeListener(this)
            syncAssetsForMode(forceTextures = config.mode == WallpaperMode.CELESTIAL)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            isVisibleEngine = visible
            if (visible) {
                renderer?.onVisibilityWake()
                glSurfaceView?.onResume()
                registerSensorsIfEnabled()
                syncAssetsForMode(forceTextures = false)
            } else {
                sensorManager?.unregisterListener(this)
                glSurfaceView?.onPause()
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            sensorManager?.unregisterListener(this)
            glSurfaceView?.onPause()
            super.onSurfaceDestroyed(holder)
        }

        override fun onOffsetsChanged(
            xOffset: Float,
            yOffset: Float,
            xOffsetStep: Float,
            yOffsetStep: Float,
            xPixelOffset: Int,
            yPixelOffset: Int,
        ) {
            renderer?.setSwipeOffset(xOffset)
        }

        override fun onSharedPreferenceChanged(
            sharedPreferences: SharedPreferences?,
            key: String?,
        ) {
            val updated = TerraWallpaperPrefs.load(applicationContext)
            val modeChanged = updated.mode != activeConfig.mode
            val planetChanged = updated.planetId != lastLoadedPlanet
            activeConfig = updated
            lastLoadedPlanet = updated.planetId
            renderer?.updateConfig(updated)
            if (isVisibleEngine) {
                sensorManager?.unregisterListener(this)
                registerSensorsIfEnabled()
            }
            val needTextures =
                updated.mode == WallpaperMode.CELESTIAL && (planetChanged || modeChanged)
            syncAssetsForMode(forceTextures = needTextures)
        }

        override fun onSensorChanged(event: SensorEvent?) {
            val sensorEvent = event ?: return
            if (sensorEvent.sensor.type == Sensor.TYPE_GAME_ROTATION_VECTOR) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, sensorEvent.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                val pitchDeg = Math.toDegrees(orientationAngles[1].toDouble()).toFloat() * 0.25f
                val rollDeg = Math.toDegrees(orientationAngles[2].toDouble()).toFloat() * 0.30f
                renderer?.setGyroTilt(pitchDeg, rollDeg)
            } else if (sensorEvent.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                val pitchDeg = sensorEvent.values[1] * 0.9f
                val rollDeg = sensorEvent.values[0] * 1.1f
                renderer?.setGyroTilt(pitchDeg, rollDeg)
            }
        }

        override fun onAccuracyChanged(
            sensor: Sensor?,
            accuracy: Int,
        ) = Unit

        override fun onDestroy() {
            TerraWallpaperPrefs.prefs(applicationContext).unregisterOnSharedPreferenceChangeListener(this)
            sensorManager?.unregisterListener(this)
            glSurfaceView?.onDestroyView()
            glSurfaceView = null
            renderer = null
            scope.cancel()
            super.onDestroy()
        }

        private fun registerSensorsIfEnabled() {
            if (!activeConfig.gyroParallaxEnabled) return
            rotationSensor?.let { sensor ->
                sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
            }
        }

        private fun syncAssetsForMode(forceTextures: Boolean) {
            val snapshot = activeConfig
            scope.launch {
                if (snapshot.mode == WallpaperMode.CELESTIAL && forceTextures) {
                    val textures = TerraWallpaperWeatherSync.loadTextures(snapshot.planetId)
                    if (textures != null) {
                        renderer?.applyLoadedTextures(textures)
                    }
                }
                if (snapshot.mode == WallpaperMode.ATMOSPHERE) {
                    val weatherUpdate = TerraWallpaperWeatherSync.refreshWeatherIfStale(applicationContext, snapshot)
                    if (weatherUpdate != null) {
                        val refreshed = TerraWallpaperPrefs.load(applicationContext)
                        activeConfig = refreshed
                        renderer?.updateConfig(refreshed)
                    }
                }
            }
        }

        private inner class WallpaperGLSurfaceView(
            context: Context,
        ) : GLSurfaceView(context) {
            override fun getHolder(): SurfaceHolder = this@TerraWallpaperEngine.surfaceHolder

            fun onDestroyView() {
                try {
                    onDetachedFromWindow()
                } catch (_: Throwable) {
                    // Surface may already be released by WallpaperService.
                }
            }
        }
    }
}
