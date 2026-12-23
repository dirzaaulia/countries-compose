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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.platform.platformApplicationContext
import kotlinx.coroutines.launch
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
                    onOpenDevLab = { startActivity(Intent(this, TerraWallpaperLabActivity::class.java)) },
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
                Toast.makeText(this, "Live wallpaper picker is not available on this device.", Toast.LENGTH_LONG).show()
            }
        }
    }
}

@Composable
private fun TerraWallpaperSettingsScreen(
    onOpenDevLab: () -> Unit,
    onApplyWallpaper: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var config by remember { mutableStateOf(TerraWallpaperPrefs.load(context)) }
    var recentCities by remember { mutableStateOf(TerraWallpaperPrefs.loadRecentCities(context)) }
    var isRefreshing by remember { mutableStateOf(false) }

    val refreshWeather: () -> Unit = {
        scope.launch {
            isRefreshing = true
            TerraWallpaperWeatherSync.refreshWeatherIfStale(context, config, force = true)
            config = TerraWallpaperPrefs.load(context)
            isRefreshing = false
        }
    }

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
        if (TerraWallpaperPrefs.isDevLabEnabled) {
            DevAnimationLabBanner(onOpenDevLab)
        }
        WallpaperModeSelector(config.mode) { mode ->
            TerraWallpaperPrefs.setMode(context, mode)
            config = TerraWallpaperPrefs.load(context)
        }
        if (config.mode == WallpaperMode.CELESTIAL) {
            CelestialSettingsSection(
                config = config,
                recentCities = recentCities,
                onSelectPlanet = {
                    TerraWallpaperPrefs.setPlanet(context, it)
                    config = config.copy(planetId = it)
                },
                onSelectCity = { city ->
                    TerraWallpaperPrefs.selectCity(context, city)
                    config = TerraWallpaperPrefs.load(context)
                    recentCities = TerraWallpaperPrefs.loadRecentCities(context)
                },
                onToggleGyro = {
                    TerraWallpaperPrefs.setGyroParallax(context, it)
                    config = config.copy(gyroParallaxEnabled = it)
                },
                onToggleAutoRotate = {
                    TerraWallpaperPrefs.setAutoRotate(context, it)
                    config = config.copy(autoRotateEnabled = it)
                },
            )
        } else {
            AtmosphereSettingsSection(
                config = config,
                recentCities = recentCities,
                isRefreshing = isRefreshing,
                onRefreshNow = refreshWeather,
                onSelectCity = { city ->
                    TerraWallpaperPrefs.selectCity(context, city)
                    config = TerraWallpaperPrefs.load(context)
                    recentCities = TerraWallpaperPrefs.loadRecentCities(context)
                    refreshWeather()
                },
                onToggleGyro = {
                    TerraWallpaperPrefs.setGyroParallax(context, it)
                    config = config.copy(gyroParallaxEnabled = it)
                },
                onToggleDecimalTemp = {
                    TerraWallpaperPrefs.setShowDecimalTemp(context, it)
                    config = config.copy(showDecimalTemp = it)
                },
            )
        }
        Spacer(Modifier.height(6.dp))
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
        Text("TERRA OS EXPERIENCE", color = Color(0xFF38BDF8), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Text("Live Wallpaper", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "Pure deep-space Celestial 3D super wallpaper or Atmospheric weather widget with live Open-Meteo telemetry.",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun DevAnimationLabBanner(onOpen: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0x22F59E0B),
        border = BorderStroke(1.dp, Color(0x66FBBF24)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("INTERNAL TEST ONLY", color = Color(0xFFFBBF24), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(
                text = "Preview all 8 atmospheric weather animations, 4 Celestial 3D planets, and the 24h solar slider fullscreen.",
                color = Color(0xFFFEF3C7),
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
            OutlinedButton(
                onClick = onOpen,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xAAFBBF24)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("OPEN DEV ANIMATION LAB", color = Color(0xFFFDE68A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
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
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WallpaperSelectionChip("Celestial 3D", selectedMode == WallpaperMode.CELESTIAL) { onSelect(WallpaperMode.CELESTIAL) }
            WallpaperSelectionChip("Atmospheric Widget", selectedMode == WallpaperMode.ATMOSPHERE) { onSelect(WallpaperMode.ATMOSPHERE) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CelestialSettingsSection(
    config: TerraWallpaperConfig,
    recentCities: List<WallpaperCity>,
    onSelectPlanet: (PlanetId) -> Unit,
    onSelectCity: (WallpaperCity) -> Unit,
    onToggleGyro: (Boolean) -> Unit,
    onToggleAutoRotate: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        WallpaperSectionLabel("CELESTIAL BODY")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TerraWallpaperPrefs.SUPPORTED_PLANETS.forEach { planet ->
                WallpaperSelectionChip(planet.name.lowercase().replaceFirstChar { it.uppercase() }, config.planetId == planet) {
                    onSelectPlanet(planet)
                }
            }
        }
        if (config.planetId == PlanetId.EARTH) {
            WallpaperSectionLabel("EARTH FOCUS CITY")
            WallpaperCitySearchSection(config.city, recentCities, onSelectCity)
        }
        WallpaperSectionLabel("MOTION")
        WallpaperToggleCard("Gyroscope 3D Tilt", "Spring-damped orbital parallax", config.gyroParallaxEnabled, onToggleGyro)
        WallpaperToggleCard("Slow Orbital Drift", "Continuous deep-space planetary spin", config.autoRotateEnabled, onToggleAutoRotate)
    }
}

@Composable
private fun AtmosphereSettingsSection(
    config: TerraWallpaperConfig,
    recentCities: List<WallpaperCity>,
    isRefreshing: Boolean,
    onRefreshNow: () -> Unit,
    onSelectCity: (WallpaperCity) -> Unit,
    onToggleGyro: (Boolean) -> Unit,
    onToggleDecimalTemp: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        WallpaperSectionLabel("LIVE WEATHER & TELEMETRY")
        LiveWeatherTelemetryCard(config, isRefreshing, onRefreshNow)
        WallpaperSectionLabel("CITY SEARCH (GLOBAL · OPEN-METEO)")
        WallpaperCitySearchSection(config.city, recentCities, onSelectCity)
        WallpaperSectionLabel("DISPLAY & INTERACTION")
        WallpaperToggleCard("Show Decimal Temp (0.1°)", "Display exact tenths like 31.2°", config.showDecimalTemp, onToggleDecimalTemp)
        WallpaperToggleCard("Gyroscope Depth Parallax", "Shifts sky, clouds & reflections with tilt", config.gyroParallaxEnabled, onToggleGyro)
    }
}
