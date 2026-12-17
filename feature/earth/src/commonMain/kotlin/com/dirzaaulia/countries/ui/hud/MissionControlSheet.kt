package com.dirzaaulia.countries.ui.hud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.ui.components.AdaptiveInfoSheet
import com.dirzaaulia.countries.ui.components.MinimalistCloseButton
import com.dirzaaulia.countries.ui.components.UiSymbol

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MissionControlSheet(
    currentPage: Int,
    moonDistanceKm: Double,
    showBorders: Boolean,
    onToggleBorders: () -> Unit,
    showSatellites: Boolean,
    onToggleSatellites: () -> Unit,
    showHazards: Boolean,
    onToggleHazards: () -> Unit,
    showAurora: Boolean,
    onToggleAurora: () -> Unit,
    showTimezones: Boolean,
    onToggleTimezones: () -> Unit,
    showTectonic: Boolean,
    onToggleTectonic: () -> Unit,
    onCloseMissionControl: () -> Unit,
    onOpenLegend: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInfo: () -> Unit,
) {
    AdaptiveInfoSheet(
        onDismissRequest = onCloseMissionControl,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color(0xF209111E),
        contentColor = Color.White,
        scrimColor = Color.Transparent,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = Color(0xFF64748B),
                width = 36.dp,
                height = 4.dp,
            )
        },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MISSION CONTROL",
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text =
                            when (currentPage) {
                                0 -> "Solar System overview"
                                1 -> "Earth operations"
                                2 -> "Moon operations"
                                else -> "Mars operations"
                            },
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                MinimalistCloseButton(onClick = onCloseMissionControl)
            }

            MissionStatusCard(
                currentPage = currentPage,
                moonDistanceKm = moonDistanceKm,
            )

            MissionActionRow(
                title = "Map legend and symbology",
                symbol = UiSymbol.Info,
                tint = Color(0xFF38BDF8),
                onClick = {
                    onCloseMissionControl()
                    onOpenLegend()
                },
            )

            MissionActionRow(
                title = "Module Manager & Settings",
                symbol = UiSymbol.Layers,
                tint = Color(0xFF38BDF8),
                onClick = {
                    onCloseMissionControl()
                    onOpenSettings()
                },
            )

            MissionActionRow(
                title = "App & Developer Information",
                symbol = UiSymbol.Info,
                tint = Color(0xFF38BDF8),
                onClick = {
                    onCloseMissionControl()
                    onOpenInfo()
                },
            )

            if (currentPage == 1) {
                EarthLayerTogglesGrid(
                    showBorders = showBorders,
                    onToggleBorders = onToggleBorders,
                    showSatellites = showSatellites,
                    onToggleSatellites = onToggleSatellites,
                    showHazards = showHazards,
                    onToggleHazards = onToggleHazards,
                    showAurora = showAurora,
                    onToggleAurora = onToggleAurora,
                    showTimezones = showTimezones,
                    onToggleTimezones = onToggleTimezones,
                    showTectonic = showTectonic,
                    onToggleTectonic = onToggleTectonic,
                )
            }
        }
    }
}

@Composable
private fun EarthLayerTogglesGrid(
    showBorders: Boolean,
    onToggleBorders: () -> Unit,
    showSatellites: Boolean,
    onToggleSatellites: () -> Unit,
    showHazards: Boolean,
    onToggleHazards: () -> Unit,
    showAurora: Boolean,
    onToggleAurora: () -> Unit,
    showTimezones: Boolean,
    onToggleTimezones: () -> Unit,
    showTectonic: Boolean,
    onToggleTectonic: () -> Unit,
) {
    Text(
        text = "VISUALIZATION LAYERS",
        color = Color(0xFF94A3B8),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LayerToggleCard(
            "Borders",
            if (showBorders) "Adaptive" else "Off",
            UiSymbol.Earth,
            showBorders,
            Color(0xFF38BDF8),
            onToggleBorders,
            Modifier.weight(1f),
        )
        LayerToggleCard(
            "Satellites",
            if (showSatellites) "NASA Eyes Fleet" else "Off",
            UiSymbol.Iss,
            showSatellites,
            Color(0xFF38BDF8),
            onToggleSatellites,
            Modifier.weight(1f),
        )
        LayerToggleCard(
            "Hazards",
            if (showHazards) "NASA Events" else "Off",
            UiSymbol.Hazard,
            showHazards,
            Color(0xFFEF4444),
            onToggleHazards,
            Modifier.weight(1f),
        )
    }
    Spacer(Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LayerToggleCard(
            "Aurora",
            if (showAurora) "Oval" else "Off",
            UiSymbol.Clear,
            showAurora,
            Color(0xFF10B981),
            onToggleAurora,
            Modifier.weight(1f),
        )
        LayerToggleCard(
            "Timezones",
            if (showTimezones) "24 Grid" else "Off",
            UiSymbol.Time,
            showTimezones,
            Color(0xFF38BDF8),
            onToggleTimezones,
            Modifier.weight(1f),
        )
        LayerToggleCard(
            "Tectonic",
            if (showTectonic) "Plates/Quakes" else "Off",
            UiSymbol.Landscape,
            showTectonic,
            Color(0xFFEF4444),
            onToggleTectonic,
            Modifier.weight(1f),
        )
    }
}
