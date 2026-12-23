package com.dirzaaulia.countries.wallpaper

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dirzaaulia.countries.platform.platformApplicationContext
import android.graphics.Color as AndroidColor

class TerraWallpaperLabActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!TerraWallpaperPrefs.isDevLabEnabled) {
            finish()
            return
        }
        platformApplicationContext = applicationContext
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF38BDF8))) {
                TerraWallpaperLabScreen(
                    baseConfig = remember { TerraWallpaperPrefs.load(applicationContext) },
                    onApplyDemo = { mode, planet, preset, hour ->
                        TerraWallpaperPrefs.setMode(applicationContext, mode)
                        if (mode == WallpaperMode.CELESTIAL) {
                            TerraWallpaperPrefs.setPlanet(applicationContext, planet)
                            TerraWallpaperPrefs.clearDemoOverride(applicationContext)
                        } else {
                            TerraWallpaperPrefs.setDemoOverride(applicationContext, preset.weatherCode, hour)
                        }
                        launchLiveWallpaperPicker()
                    },
                    onResetLive = {
                        TerraWallpaperPrefs.clearDemoOverride(applicationContext)
                        Toast.makeText(this, "Demo override cleared. Syncing live weather.", Toast.LENGTH_SHORT).show()
                        finish()
                    },
                    onClose = ::finish,
                )
            }
        }
    }

    private fun launchLiveWallpaperPicker() {
        val intent =
            Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(packageName, TerraLiveWallpaperService::class.java.name),
                )
            }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Demo applied. Open your live wallpaper picker to view.", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
private fun TerraWallpaperLabScreen(
    baseConfig: TerraWallpaperConfig,
    onApplyDemo: (WallpaperMode, com.dirzaaulia.countries.domain.solarsystem.PlanetId, WeatherLabPreset, Float) -> Unit,
    onResetLive: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(WallpaperMode.ATMOSPHERE) }
    var planet by remember { mutableStateOf(baseConfig.planetId) }
    var preset by remember { mutableStateOf(WEATHER_LAB_PRESETS[2]) }
    var hourFloat by remember { mutableFloatStateOf(preset.defaultHour) }
    var controlsVisible by remember { mutableStateOf(true) }

    val previewConfig =
        remember(baseConfig, mode, planet, preset, hourFloat) {
            baseConfig.copy(
                mode = mode,
                planetId = planet,
                weatherCode = preset.weatherCode,
                tempC = preset.sampleTempC,
                isDemoActive = mode == WallpaperMode.ATMOSPHERE,
                demoWeatherCode = preset.weatherCode,
                demoHourFloat = hourFloat,
                showDecimalTemp = true,
            )
        }
    val renderer = remember { TerraWallpaperGLRenderer(context.applicationContext, previewConfig) }
    LaunchedEffect(previewConfig) { renderer.updateConfig(previewConfig) }
    LaunchedEffect(mode, planet) {
        if (mode == WallpaperMode.CELESTIAL) {
            TerraWallpaperWeatherSync.loadTextures(planet)?.let(renderer::applyLoadedTextures)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF030712))) {
        LabGLSurface(
            renderer = renderer,
            modifier =
                Modifier
                    .fillMaxSize()
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        controlsVisible = !controlsVisible
                    },
        )
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
        ) {
            LabTopBar(onClose)
        }
        AnimatedVisibility(
            visible = controlsVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding(),
        ) {
            LabControlDrawer(
                mode = mode,
                selectedPlanet = planet,
                selectedPreset = preset,
                hourFloat = hourFloat,
                onModeChange = {
                    mode = it
                    renderer.onVisibilityWake()
                },
                onPlanetChange = { planet = it },
                onPresetChange = {
                    preset = it
                    hourFloat = it.defaultHour
                },
                onHourChange = { hourFloat = it },
                onApplyHome = { onApplyDemo(mode, planet, preset, hourFloat) },
                onResetLive = onResetLive,
            )
        }
    }
}

@Composable
private fun LabTopBar(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = RoundedCornerShape(12.dp), color = Color(0x99030712)) {
            Text(
                text = "DEV ANIMATION LAB  ·  TAP TO HIDE UI",
                color = Color(0xFF7DD3FC),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }
        IconButton(onClick = onClose, modifier = Modifier.background(Color(0x99030712), RoundedCornerShape(12.dp))) {
            Icon(Icons.Outlined.Close, contentDescription = "Close Animation Lab", tint = Color.White)
        }
    }
}

@Composable
private fun LabGLSurface(
    renderer: TerraWallpaperGLRenderer,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var glView by remember { mutableStateOf<GLSurfaceView?>(null) }

    DisposableEffect(lifecycleOwner, glView) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> {
                        renderer.onVisibilityWake()
                        glView?.onResume()
                    }
                    Lifecycle.Event.ON_PAUSE -> glView?.onPause()
                    else -> Unit
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView?.onPause()
        }
    }

    AndroidView(
        factory = { ctx ->
            GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                preserveEGLContextOnPause = true
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                glView = this
            }
        },
        modifier = modifier,
    )
}
