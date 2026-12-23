package com.dirzaaulia.countries.wallpaper

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import java.util.Locale
import kotlin.math.roundToInt

internal data class WeatherLabPreset(
    val id: String,
    val label: String,
    val weatherCode: Int,
    val defaultHour: Float,
    val sampleTempC: Double,
)

internal val WEATHER_LAB_PRESETS =
    listOf(
        WeatherLabPreset("clear_day", "Clear Day", 0, 12.5f, 30.2),
        WeatherLabPreset("clear_night", "Clear Night", 0, 22.5f, 21.8),
        WeatherLabPreset("partly_cloudy", "Partly Cloudy", 2, 11.5f, 31.1),
        WeatherLabPreset("overcast", "Overcast", 3, 14.0f, 24.4),
        WeatherLabPreset("fog", "Fog & Mist", 45, 7.0f, 16.2),
        WeatherLabPreset("rain", "Rain", 61, 16.5f, 23.0),
        WeatherLabPreset("storm", "Thunderstorm", 95, 20.5f, 21.5),
        WeatherLabPreset("snow", "Snowfall", 73, 17.5f, -3.4),
    )

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LabControlDrawer(
    mode: WallpaperMode,
    selectedPlanet: PlanetId,
    selectedPreset: WeatherLabPreset,
    hourFloat: Float,
    onModeChange: (WallpaperMode) -> Unit,
    onPlanetChange: (PlanetId) -> Unit,
    onPresetChange: (WeatherLabPreset) -> Unit,
    onHourChange: (Float) -> Unit,
    onApplyHome: () -> Unit,
    onResetLive: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color(0xD9030712),
        border = BorderStroke(1.dp, Color(0x3338BDF8)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LabModeRow(mode, onModeChange)
            if (mode == WallpaperMode.ATMOSPHERE) {
                WallpaperSectionLabel("WEATHER ANIMATIONS (8 MODES)")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    WEATHER_LAB_PRESETS.forEach { preset ->
                        WallpaperSelectionChip(preset.label, selectedPreset.id == preset.id) {
                            onPresetChange(preset)
                        }
                    }
                }
                LabTimeSlider(hourFloat, onHourChange)
            } else {
                WallpaperSectionLabel("CELESTIAL 3D PLANETS (4 MODES)")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TerraWallpaperPrefs.SUPPORTED_PLANETS.forEach { planet ->
                        val title = planet.name.lowercase(Locale.US).replaceFirstChar { it.uppercase() }
                        WallpaperSelectionChip(title, selectedPlanet == planet) { onPlanetChange(planet) }
                    }
                }
            }
            LabActionButtons(onApplyHome, onResetLive)
        }
    }
}

@Composable
private fun LabModeRow(
    mode: WallpaperMode,
    onModeChange: (WallpaperMode) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WallpaperSelectionChip("Atmospheric (8)", mode == WallpaperMode.ATMOSPHERE) {
            onModeChange(WallpaperMode.ATMOSPHERE)
        }
        WallpaperSelectionChip("Celestial 3D (4)", mode == WallpaperMode.CELESTIAL) {
            onModeChange(WallpaperMode.CELESTIAL)
        }
    }
}

@Composable
private fun LabTimeSlider(
    hourFloat: Float,
    onHourChange: (Float) -> Unit,
) {
    val h = hourFloat.toInt().coerceIn(0, 23)
    val m = ((hourFloat - h) * 60f).roundToInt().coerceIn(0, 59)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WallpaperSectionLabel("SOLAR TIME")
            Text(
                text = String.format(Locale.US, "%02d:%02d", h, m),
                color = Color(0xFF7DD3FC),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Slider(
            value = hourFloat,
            onValueChange = onHourChange,
            valueRange = 0f..23.98f,
            colors =
                SliderDefaults.colors(
                    thumbColor = Color(0xFF38BDF8),
                    activeTrackColor = Color(0xFF0284C7),
                    inactiveTrackColor = Color(0xFF1E293B),
                ),
        )
    }
}

@Composable
private fun LabActionButtons(
    onApplyHome: () -> Unit,
    onResetLive: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onResetLive,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0x5594A3B8)),
            modifier = Modifier.weight(1f).height(48.dp),
        ) {
            Text("RESET TO LIVE", color = Color(0xFFE2E8F0), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = onApplyHome,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
            modifier = Modifier.weight(1f).height(48.dp),
        ) {
            Text("APPLY TO HOME", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
