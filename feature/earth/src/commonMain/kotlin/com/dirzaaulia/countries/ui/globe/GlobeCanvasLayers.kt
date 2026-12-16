package com.dirzaaulia.countries.ui.globe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.astronomy.FinancialMarket
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.domain.country.LatLng
import com.dirzaaulia.countries.domain.country.NasaNaturalEvent
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.globe.Point3D
import com.dirzaaulia.countries.domain.globe.toRadians
import com.dirzaaulia.countries.domain.satellite.SatelliteTelemetry
import com.dirzaaulia.countries.domain.tectonic.Earthquake
import com.dirzaaulia.countries.domain.tectonic.TectonicPlate
import com.dirzaaulia.countries.ui.components.SemanticIcon
import com.dirzaaulia.countries.ui.components.UiSymbol
import com.dirzaaulia.countries.ui.overlay.drawAuroralOval
import com.dirzaaulia.countries.ui.overlay.drawCartographicBorders
import com.dirzaaulia.countries.ui.overlay.drawCountryHighlights
import com.dirzaaulia.countries.ui.overlay.drawFlightPathSimulator
import com.dirzaaulia.countries.ui.overlay.drawNasaHazards
import com.dirzaaulia.countries.ui.overlay.drawSatelliteFleet
import com.dirzaaulia.countries.ui.overlay.drawStockExchangesLayer
import com.dirzaaulia.countries.ui.overlay.drawTectonicLayer
import com.dirzaaulia.countries.ui.overlay.drawTimezoneMeridians
import com.dirzaaulia.countries.ui.overlay.drawTrueSizeComparisonOverlay
import com.dirzaaulia.countries.ui.overlay.drawTwilightBands
import com.dirzaaulia.countries.ui.solarsystem.drawDeepSpaceStarfield
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class GlobeCanvasData(
    val state: GlobeState,
    val animations: GlobeAnimationValues,
    val sunVector: Point3D,
    val countries: List<Country>,
    val selectedCountryId: String?,
    val showBorders: Boolean,
    val showSatellites: Boolean,
    val showHazards: Boolean,
    val showAurora: Boolean,
    val kpIndex: Double,
    val satelliteFleet: List<SatelliteTelemetry>,
    val selectedSatellite: SatelliteTelemetry?,
    val hazards: List<NasaNaturalEvent>,
    val flightRoute: List<LatLng>?,
    val isSupersonic: Boolean,
    val quizTargetCountryId: String?,
    val quizIsCorrect: Boolean?,
    val comparisonCountryA: Country?,
    val comparisonCountryB: Country?,
    val isComparing: Boolean,
    val isTimezoneLayerActive: Boolean,
    val selectedMeridianOffset: Int?,
    val isTectonicLayerActive: Boolean,
    val tectonicPlates: List<TectonicPlate>,
    val earthquakes: List<Earthquake>,
    val selectedPlateId: String?,
    val selectedEarthquakeId: String?,
    val minMagnitudeFilter: Double,
    val isMarketLayerActive: Boolean,
    val markets: List<FinancialMarket>,
    val selectedMarketId: String?,
    val currentUtcTimeMillis: Long,
)

internal fun DrawScope.drawGlobeLayers(
    data: GlobeCanvasData,
    textMeasurer: TextMeasurer,
    daylightBordersPath: Path,
    nightBordersPath: Path,
    onSatPosCalculated: (String, Offset) -> Unit,
    onClearSatPositions: () -> Unit,
) {
    val canvasCenter = center
    val currentRadius = minOf(size.width, size.height) * 0.38f * data.state.zoom
    val radX =
        data.state.rotationX
            .toDouble()
            .toRadians
    val radY =
        data.state.rotationY
            .toDouble()
            .toRadians
    val cosX = cos(radX)
    val sinX = sin(radX)
    val cosY = cos(radY)
    val sinY = sin(radY)
    val anim = data.animations

    drawDeepSpaceStarfield(anim.starTwinkle, currentRadius * currentRadius, canvasCenter, size, data.state.rotationY, data.state.rotationX)
    drawTwilightBands(data.sunVector, currentRadius, canvasCenter, cosX, sinX, cosY, sinY)

    if (data.isTimezoneLayerActive) {
        drawTimezoneMeridians(data.selectedMeridianOffset, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, textMeasurer)
    }
    if (data.isTectonicLayerActive) {
        drawTectonicLayer(data.tectonicPlates, data.earthquakes, data.selectedPlateId, data.selectedEarthquakeId, data.minMagnitudeFilter, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, anim.strobeAlpha, anim.beaconPulse)
    }
    if (data.isMarketLayerActive && data.markets.isNotEmpty()) {
        drawStockExchangesLayer(data.markets, data.selectedMarketId, data.currentUtcTimeMillis, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, anim.strobeAlpha, anim.beaconPulse)
    }
    if (data.showBorders) {
        drawCartographicBorders(data.countries, data.selectedCountryId, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, data.sunVector, daylightBordersPath, nightBordersPath, data.state.isDragging)
    }

    val highlightCountryId =
        if (data.quizTargetCountryId != null && data.quizIsCorrect == true) data.quizTargetCountryId else data.selectedCountryId
    drawCountryHighlights(data.countries, highlightCountryId, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, anim.strobeAlpha, data.quizTargetCountryId != null && data.quizIsCorrect == true, data.quizTargetCountryId != null)

    if (data.isComparing && data.comparisonCountryA != null && data.comparisonCountryB != null) {
        drawTrueSizeComparisonOverlay(data.comparisonCountryA, data.comparisonCountryB, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, anim.strobeAlpha)
    }
    drawFlightPathSimulator(data.flightRoute, anim.planeProgress, data.isSupersonic, currentRadius, canvasCenter, cosX, sinX, cosY, sinY)
    if (data.showHazards) {
        drawNasaHazards(data.hazards, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, anim.strobeAlpha, anim.beaconPulse)
    }
    if (data.showSatellites && data.satelliteFleet.isNotEmpty()) {
        drawSatelliteFleet(data.satelliteFleet, data.selectedSatellite, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, anim.strobeAlpha, textMeasurer, data.state.isDragging, onSatPosCalculated)
    } else {
        onClearSatPositions()
    }
    if (data.showAurora) {
        drawAuroralOval(data.kpIndex, data.sunVector, anim.auroraWaveProgress, currentRadius, canvasCenter, cosX, sinX, cosY, sinY, data.state.isDragging)
    }
}

@Composable
internal fun GlobeSatelliteBadges(
    fleet: List<SatelliteTelemetry>,
    selectedSatellite: SatelliteTelemetry?,
    satScreenPositions: Map<String, Offset>,
    onSelect: ((SatelliteTelemetry?) -> Unit)?,
) {
    fleet.forEach { sat ->
        val pos = satScreenPositions[sat.id] ?: return@forEach
        val isSelected = selectedSatellite?.id == sat.id
        val satColor = getSatelliteColor(sat.id)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xF20B1220),
            border = BorderStroke(1.dp, if (isSelected) satColor else satColor.copy(alpha = 0.5f)),
            shadowElevation = 6.dp,
            modifier =
                Modifier
                    .offset { IntOffset((pos.x + 12).roundToInt(), (pos.y - 12).roundToInt()) }
                    .clickable { onSelect?.invoke(sat) },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SemanticIcon(UiSymbol.Iss, sat.acronym, satColor, Modifier.size(13.dp))
                Text(sat.acronym, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(satColor))
                Text("${sat.altitudeKm.toInt()} km", color = satColor, fontSize = 9.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
internal fun GlobeZoomControlsHud(
    zoom: Float,
    onZoomIn: () -> Unit,
    onResetZoom: () -> Unit,
    onZoomOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xDD0B1220),
        border = BorderStroke(1.dp, Color(0x33FFFFFF)),
        shadowElevation = 8.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(modifier = Modifier.size(38.dp).clip(CircleShape).clickable(onClick = onZoomIn), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Add, contentDescription = "Zoom in", tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
            }
            Box(
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onResetZoom).padding(horizontal = 6.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("${round(zoom * 10.0) / 10.0}x", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(modifier = Modifier.size(38.dp).clip(CircleShape).clickable(onClick = onZoomOut), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Remove, contentDescription = "Zoom out", tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
            }
        }
    }
}

private fun getSatelliteColor(satelliteId: String): Color =
    when (satelliteId) {
        "ISS" -> Color(0xFF38BDF8)
        "CSS" -> Color(0xFFF59E0B)
        "HST" -> Color(0xFFA855F7)
        "JWST" -> Color(0xFFEAB308)
        "TERRA" -> Color(0xFF10B981)
        "AQUA" -> Color(0xFF06B6D4)
        "AURA" -> Color(0xFF818CF8)
        "LDST8" -> Color(0xFF34D399)
        "LDST9" -> Color(0xFF2DD4BF)
        "ICEST2" -> Color(0xFF67E8F9)
        "OCO2" -> Color(0xFFA3E635)
        "TESS" -> Color(0xFFFB7185)
        "SMAP" -> Color(0xFFF97316)
        else -> Color(0xFF38BDF8)
    }
