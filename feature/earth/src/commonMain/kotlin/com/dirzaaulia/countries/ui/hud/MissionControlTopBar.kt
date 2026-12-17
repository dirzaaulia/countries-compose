package com.dirzaaulia.countries.ui.hud

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.satellite.SatelliteTelemetry

@Composable
fun MissionControlTopBar(
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
    showBorders: Boolean,
    onToggleBorders: () -> Unit,
    showSatellites: Boolean,
    onToggleSatellites: () -> Unit,
    showHazards: Boolean,
    onToggleHazards: () -> Unit,
    modifier: Modifier = Modifier,
    showAurora: Boolean = true,
    onToggleAurora: () -> Unit = {},
    showTimezones: Boolean = false,
    onToggleTimezones: () -> Unit = {},
    showTectonic: Boolean = false,
    onToggleTectonic: () -> Unit = {},
    showTimeMachine: Boolean = false,
    onToggleTimeMachine: () -> Unit = {},
    showMissionControl: Boolean = false,
    onOpenMissionControl: () -> Unit = {},
    onCloseMissionControl: () -> Unit = {},
    moonDistanceKm: Double = 384400.0,
    localTime: String = "",
    utcTime: String = "LIVE UTC",
    satelliteFleet: List<SatelliteTelemetry> = emptyList(),
    selectedSatellite: SatelliteTelemetry? = null,
    onSelectSatellite: ((SatelliteTelemetry) -> Unit)? = null,
    onOpenLegend: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onOpenSpaceWeather: () -> Unit = {},
    onOpenInfo: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    earthMissionContent: @Composable (() -> Unit)? = null,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopBarIconButton(
                    contentDescription = "Back to Solar System",
                    onClick = { onSelectPage(0) },
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to Solar System",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                TimeDisplayCard(
                    utcTime = utcTime,
                    localTime = localTime,
                    modifier = Modifier.fillMaxHeight(),
                )
            }

            // Top-Center: Celestial Badge matching other planets
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xF209111E),
                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(6.dp)
                                .background(Color(0xFF38BDF8), shape = CircleShape),
                    )
                    Text(
                        text = "EARTH • HOME PLANET",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopBarIconButton(
                    contentDescription = "Mission control",
                    onClick = onOpenMissionControl,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }

    if (showMissionControl) {
        MissionControlSheet(
            currentPage = currentPage,
            moonDistanceKm = moonDistanceKm,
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
            onCloseMissionControl = onCloseMissionControl,
            onOpenLegend = onOpenLegend,
            onOpenSettings = onOpenSettings,
            onOpenInfo = onOpenInfo,
        )
    }
}
