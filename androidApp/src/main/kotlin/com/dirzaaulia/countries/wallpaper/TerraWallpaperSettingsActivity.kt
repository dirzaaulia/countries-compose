package com.dirzaaulia.countries.wallpaper

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.platform.platformApplicationContext
import android.graphics.Color as AndroidColor

class TerraWallpaperSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        platformApplicationContext = applicationContext
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF38BDF8))) {
                TerraWallpaperSettingsScreen(
                    initialConfig = remember { TerraWallpaperPrefs.load(applicationContext) },
                    onSelectMode = { TerraWallpaperPrefs.setMode(applicationContext, it) },
                    onSelectPlanet = { TerraWallpaperPrefs.setPlanet(applicationContext, it) },
                    onSelectCity = { TerraWallpaperPrefs.setCity(applicationContext, it) },
                    onToggleGyro = { TerraWallpaperPrefs.setGyroParallax(applicationContext, it) },
                    onToggleAutoRotate = { TerraWallpaperPrefs.setAutoRotate(applicationContext, it) },
                    onApplyWallpaper = ::launchLiveWallpaperPicker,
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
            try {
                startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
            } catch (_: ActivityNotFoundException) {
                Toast
                    .makeText(
                        this,
                        "Live wallpaper picker is not available on this device.",
                        Toast.LENGTH_LONG,
                    ).show()
            }
        }
    }
}

@Composable
private fun TerraWallpaperSettingsScreen(
    initialConfig: TerraWallpaperConfig,
    onSelectMode: (WallpaperMode) -> Unit,
    onSelectPlanet: (PlanetId) -> Unit,
    onSelectCity: (String) -> Unit,
    onToggleGyro: (Boolean) -> Unit,
    onToggleAutoRotate: (Boolean) -> Unit,
    onApplyWallpaper: () -> Unit,
) {
    var config by remember { mutableStateOf(initialConfig) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color(0xFF030712))
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WallpaperSettingsHeader()
        WallpaperModeSelector(config.mode) { mode ->
            config = config.copy(mode = mode)
            onSelectMode(mode)
        }
        if (config.mode == WallpaperMode.CELESTIAL) {
            CelestialSettingsSection(
                config = config,
                onSelectPlanet = {
                    config = config.copy(planetId = it)
                    onSelectPlanet(it)
                },
                onSelectCity = {
                    config = config.copy(city = it)
                    onSelectCity(it.id)
                },
                onToggleGyro = {
                    config = config.copy(gyroParallaxEnabled = it)
                    onToggleGyro(it)
                },
                onToggleAutoRotate = {
                    config = config.copy(autoRotateEnabled = it)
                    onToggleAutoRotate(it)
                },
            )
        } else {
            AtmosphereSettingsSection(
                config = config,
                onSelectCity = {
                    config = config.copy(city = it)
                    onSelectCity(it.id)
                },
                onToggleGyro = {
                    config = config.copy(gyroParallaxEnabled = it)
                    onToggleGyro(it)
                },
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onApplyWallpaper,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text("SET AS LIVE WALLPAPER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun WallpaperSettingsHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "TERRA OS EXPERIENCE",
            color = Color(0xFF38BDF8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
        )
        Text(
            text = "Live Wallpaper",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Pure deep-space Celestial 3D super wallpaper or Atmospheric glass-refraction weather widget at 60fps.",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WallpaperModeSelector(
    selectedMode: WallpaperMode,
    onSelect: (WallpaperMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WallpaperSectionLabel("WALLPAPER MODE")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WallpaperSelectionChip("Celestial 3D", selectedMode == WallpaperMode.CELESTIAL) {
                onSelect(WallpaperMode.CELESTIAL)
            }
            WallpaperSelectionChip("Atmospheric Widget", selectedMode == WallpaperMode.ATMOSPHERE) {
                onSelect(WallpaperMode.ATMOSPHERE)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CelestialSettingsSection(
    config: TerraWallpaperConfig,
    onSelectPlanet: (PlanetId) -> Unit,
    onSelectCity: (WallpaperCityPreset) -> Unit,
    onToggleGyro: (Boolean) -> Unit,
    onToggleAutoRotate: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        WallpaperSectionLabel("CELESTIAL BODY")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TerraWallpaperPrefs.SUPPORTED_PLANETS.forEach { planet ->
                WallpaperSelectionChip(
                    label = planet.name.lowercase().replaceFirstChar { it.uppercase() },
                    selected = config.planetId == planet,
                    onClick = { onSelectPlanet(planet) },
                )
            }
        }
        if (config.planetId == PlanetId.EARTH) {
            WallpaperSectionLabel("EARTH FOCUS REGION")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TerraWallpaperPrefs.CITY_PRESETS.forEach { city ->
                    WallpaperSelectionChip(city.label, config.city.id == city.id) { onSelectCity(city) }
                }
            }
        }
        WallpaperSectionLabel("MOTION")
        WallpaperToggleCard("Gyroscope 3D Tilt", "Spring-damped orbital parallax", config.gyroParallaxEnabled, onToggleGyro)
        WallpaperToggleCard("Slow Orbital Drift", "Continuous deep-space planetary spin", config.autoRotateEnabled, onToggleAutoRotate)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AtmosphereSettingsSection(
    config: TerraWallpaperConfig,
    onSelectCity: (WallpaperCityPreset) -> Unit,
    onToggleGyro: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        WallpaperSectionLabel("CITY & LIVE WEATHER (OPEN-METEO)")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TerraWallpaperPrefs.CITY_PRESETS.forEach { city ->
                WallpaperSelectionChip(city.label, config.city.id == city.id) { onSelectCity(city) }
            }
        }
        WallpaperSectionLabel("INTERACTION")
        WallpaperToggleCard("Gyroscope Depth Parallax", "Shifts sky, clouds & reflections with tilt", config.gyroParallaxEnabled, onToggleGyro)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0x1E0EA5E9),
            border = BorderStroke(1.dp, Color(0x4438BDF8)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Refractive raindrops on glass, volumetric clouds, sunbeams, aurora, and bokeh snow automatically sync with your selected city's live weather and local time.",
                color = Color(0xFFBAE6FD),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
