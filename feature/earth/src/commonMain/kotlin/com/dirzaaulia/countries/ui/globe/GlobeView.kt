package com.dirzaaulia.countries.ui.globe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.dirzaaulia.countries.data.solarsystem.PlanetTextureProvider
import com.dirzaaulia.countries.domain.astronomy.AstronomyMath
import com.dirzaaulia.countries.domain.astronomy.FinancialMarket
import com.dirzaaulia.countries.domain.astronomy.SunPosition
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.domain.country.ISSTelemetry
import com.dirzaaulia.countries.domain.country.LatLng
import com.dirzaaulia.countries.domain.country.NasaNaturalEvent
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.satellite.SatelliteTelemetry
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.domain.tectonic.Earthquake
import com.dirzaaulia.countries.domain.tectonic.TectonicPlate
import com.dirzaaulia.countries.platform.Globe3DPlatformView
import com.dirzaaulia.countries.ui.solarsystem.CelestialStarfieldBackground
import com.dirzaaulia.countries.ui.solarsystem.CelestialTextureLoadingOverlay
import kotlinx.coroutines.launch

@Composable
fun GlobeView(
    countries: List<Country>,
    selectedCountryId: String?,
    onCountrySelected: (String?) -> Unit,
    state: GlobeState,
    modifier: Modifier = Modifier,
    isPageActive: Boolean = true,
    isSheetOpen: Boolean = false,
    isSupersonic: Boolean = false,
    showBorders: Boolean = true,
    showSatellites: Boolean = true,
    showHazards: Boolean = true,
    showAurora: Boolean = true,
    kpIndex: Double = 3.6,
    satelliteFleet: List<SatelliteTelemetry> = emptyList(),
    selectedSatellite: SatelliteTelemetry? = null,
    onSatelliteSelected: ((SatelliteTelemetry?) -> Unit)? = null,
    issTelemetry: ISSTelemetry? = null,
    hazards: List<NasaNaturalEvent> = emptyList(),
    flightRoute: List<LatLng>? = null,
    quizTargetCountryId: String? = null,
    quizIsCorrect: Boolean? = null,
    onHazardSelected: ((NasaNaturalEvent) -> Unit)? = null,
    onIssSelected: ((ISSTelemetry) -> Unit)? = null,
    sunPos: SunPosition = AstronomyMath.calculateSunPosition(),
    showTimeMachine: Boolean = false,
    comparisonCountryA: Country? = null,
    comparisonCountryB: Country? = null,
    isComparing: Boolean = false,
    isTimezoneLayerActive: Boolean = false,
    selectedMeridianOffset: Int? = null,
    isTectonicLayerActive: Boolean = false,
    tectonicPlates: List<TectonicPlate> = emptyList(),
    earthquakes: List<Earthquake> = emptyList(),
    selectedPlateId: String? = null,
    selectedEarthquakeId: String? = null,
    minMagnitudeFilter: Double = 4.5,
    onEarthquakeSelected: ((Earthquake?) -> Unit)? = null,
    isMarketLayerActive: Boolean = false,
    markets: List<FinancialMarket> = emptyList(),
    selectedMarketId: String? = null,
    currentUtcTimeMillis: Long = 0L,
    onMarketSelected: ((FinancialMarket?) -> Unit)? = null,
    onZoomOutToSolarSystem: (() -> Unit)? = null,
    onManualDragStart: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()
    val animations = rememberGlobeAnimations(isSheetOpen, isPageActive, showAurora, isSupersonic, quizTargetCountryId, flightRoute)
    val issScreenPos by remember { mutableStateOf<Offset?>(null) }
    val satScreenPositions = remember { mutableStateMapOf<String, Offset>() }
    val daylightBordersPath = remember { Path() }
    val nightBordersPath = remember { Path() }

    val currentCountries by rememberUpdatedState(countries)
    val currentHazards by rememberUpdatedState(hazards)
    val currentIssTelemetry by rememberUpdatedState(issTelemetry)
    val currentSatelliteFleet by rememberUpdatedState(satelliteFleet)
    val currentShowSatellites by rememberUpdatedState(showSatellites)
    val currentShowHazards by rememberUpdatedState(showHazards)
    val currentOnCountrySelected by rememberUpdatedState(onCountrySelected)
    val currentOnHazardSelected by rememberUpdatedState(onHazardSelected)
    val currentOnIssSelected by rememberUpdatedState(onIssSelected)
    val currentOnSatelliteSelected by rememberUpdatedState(onSatelliteSelected)
    val currentOnZoomOutToSolarSystem by rememberUpdatedState(onZoomOutToSolarSystem)
    val currentOnManualDragStart by rememberUpdatedState(onManualDragStart)
    val currentSunPos by rememberUpdatedState(sunPos)
    val currentIsMarketLayerActive by rememberUpdatedState(isMarketLayerActive)
    val currentMarkets by rememberUpdatedState(markets)
    val currentOnMarketSelected by rememberUpdatedState(onMarketSelected)

    GlobeTimeMachineEffect(currentUtcTimeMillis, showTimeMachine, state)

    val gestureCallbacks =
        remember {
            GlobeGestureCallbacks(
                getCountries = { currentCountries },
                getHazards = { currentHazards },
                getIssTelemetry = { currentIssTelemetry },
                getIssScreenPos = { issScreenPos },
                getSatelliteFleet = { currentSatelliteFleet },
                getShowSatellites = { currentShowSatellites },
                getShowHazards = { currentShowHazards },
                getIsMarketLayerActive = { currentIsMarketLayerActive },
                getMarkets = { currentMarkets },
                onCountrySelected = { currentOnCountrySelected(it) },
                onHazardSelected = { currentOnHazardSelected?.invoke(it) },
                onIssSelected = { currentOnIssSelected?.invoke(it) },
                onSatelliteSelected = { currentOnSatelliteSelected?.invoke(it) },
                onMarketSelected = { currentOnMarketSelected?.invoke(it) },
                onZoomOutToSolarSystem = { currentOnZoomOutToSolarSystem?.invoke() },
                onManualDragStart = { currentOnManualDragStart?.invoke() },
            )
        }

    var isTextureLoaded by remember { mutableStateOf(PlanetTextureProvider.getCachedTexture(PlanetId.EARTH) != null) }

    Box(modifier = modifier.fillMaxSize()) {
        CelestialStarfieldBackground(starTwinkle = animations.starTwinkle)

        Globe3DPlatformView(
            state = state,
            sunPosition = currentSunPos,
            isPageActive = isPageActive && (!isSheetOpen || state.isAnimating || showTimeMachine),
            onTextureLoaded = { isTextureLoaded = true },
            modifier = Modifier.fillMaxSize(),
        )

        val canvasData =
            GlobeCanvasData(
                state,
                animations,
                sunPos.vector,
                countries,
                selectedCountryId,
                showBorders,
                showSatellites,
                showHazards,
                showAurora,
                kpIndex,
                satelliteFleet,
                selectedSatellite,
                hazards,
                flightRoute,
                isSupersonic,
                quizTargetCountryId,
                quizIsCorrect,
                comparisonCountryA,
                comparisonCountryB,
                isComparing,
                isTimezoneLayerActive,
                selectedMeridianOffset,
                isTectonicLayerActive,
                tectonicPlates,
                earthquakes,
                selectedPlateId,
                selectedEarthquakeId,
                minMagnitudeFilter,
                isMarketLayerActive,
                markets,
                selectedMarketId,
                currentUtcTimeMillis,
            )

        Canvas(
            modifier =
                Modifier
                    .fillMaxSize()
                    .globeInteractionGestures(state, scope, isSheetOpen, countries.isNotEmpty(), gestureCallbacks),
        ) {
            drawGlobeLayers(
                data = canvasData,
                textMeasurer = textMeasurer,
                daylightBordersPath = daylightBordersPath,
                nightBordersPath = nightBordersPath,
                onSatPosCalculated = { id, pos -> satScreenPositions[id] = pos },
                onClearSatPositions = { satScreenPositions.clear() },
            )
        }

        if (showSatellites && satelliteFleet.isNotEmpty()) {
            GlobeSatelliteBadges(satelliteFleet, selectedSatellite, satScreenPositions, onSatelliteSelected)
        }

        GlobeZoomControlsHud(
            zoom = state.zoom,
            onZoomIn = { scope.launch { state.zoomIn() } },
            onResetZoom = { scope.launch { state.resetZoom() } },
            onZoomOut = { scope.launch { state.zoomOut() } },
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp),
        )

        CelestialTextureLoadingOverlay(planetName = "Earth", isLoading = !isTextureLoaded)
    }
}
