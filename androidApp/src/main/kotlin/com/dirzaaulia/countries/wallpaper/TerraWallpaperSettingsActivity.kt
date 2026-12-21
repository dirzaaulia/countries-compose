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
                    onSelectPlanet = { TerraWallpaperPrefs.setPlanet(applicationContext, it) },
                    onSelectCity = { TerraWallpaperPrefs.setCity(applicationContext, it) },
                    onToggleGyro = { TerraWallpaperPrefs.setGyroParallax(applicationContext, it) },
                    onToggleWeather = { TerraWallpaperPrefs.setWeatherFx(applicationContext, it) },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TerraWallpaperSettingsScreen(
    initialConfig: TerraWallpaperConfig,
    onSelectPlanet: (PlanetId) -> Unit,
    onSelectCity: (String) -> Unit,
    onToggleGyro: (Boolean) -> Unit,
    onToggleWeather: (Boolean) -> Unit,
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
        Text(
            text = "TERRA OS EXPERIENCE",
            color = Color(0xFF38BDF8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
        )
        Text(
            text = "3D Live Wallpaper",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Fullscreen 60fps OpenGL planetary surface for your Home & Lock Screen. Automatically pauses when hidden.",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )

        WallpaperSectionLabel("CELESTIAL BODY")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TerraWallpaperPrefs.SUPPORTED_PLANETS.forEach { planet ->
                WallpaperSelectionChip(
                    label = planet.name.lowercase().replaceFirstChar { it.uppercase() },
                    selected = config.planetId == planet,
                    onClick = {
                        config = config.copy(planetId = planet)
                        onSelectPlanet(planet)
                    },
                )
            }
        }

        WallpaperSectionLabel("CITY FOCUS & LIVE WEATHER (OPEN-METEO)")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TerraWallpaperPrefs.CITY_PRESETS.forEach { city ->
                WallpaperSelectionChip(
                    label = city.label,
                    selected = config.city.id == city.id,
                    onClick = {
                        config = config.copy(city = city)
                        onSelectCity(city.id)
                    },
                )
            }
        }

        WallpaperSectionLabel("MOTION & ATMOSPHERE")
        WallpaperToggleCard("Gyroscope 3D Tilt", "Subtle parallax following phone angle", config.gyroParallaxEnabled) {
            config = config.copy(gyroParallaxEnabled = it)
            onToggleGyro(it)
        }
        WallpaperToggleCard("Atmospheric Weather FX", "Rain, snow, lightning & polar aurora", config.weatherFxEnabled) {
            config = config.copy(weatherFxEnabled = it)
            onToggleWeather(it)
        }
        WallpaperToggleCard("Slow Orbital Drift", "Gentle continuous planetary rotation", config.autoRotateEnabled) {
            config = config.copy(autoRotateEnabled = it)
            onToggleAutoRotate(it)
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onApplyWallpaper,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text("SET AS 3D LIVE WALLPAPER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
