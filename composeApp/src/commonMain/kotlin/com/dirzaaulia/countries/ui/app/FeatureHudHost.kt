package com.dirzaaulia.countries.ui.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dirzaaulia.countries.ui.hud.MissionControlTopBar

@Composable
fun BoxScope.FeatureHudHost(
    features: ExplorerFeatures,
    controls: ExplorerControls,
    astronomy: ExplorerAstronomy,
    activePage: Int,
    actions: ExplorerActions,
) {
    if (activePage != 1) return

    MissionControlTopBar(
        currentPage = activePage,
        onSelectPage = actions::selectPage,
        showBorders = controls.showBorders,
        onToggleBorders = actions::toggleBorders,
        showSatellites = controls.showSatellites,
        onToggleSatellites = actions::toggleSatellites,
        showHazards = controls.showHazards,
        onToggleHazards = actions::toggleHazards,
        showAurora = controls.showAurora,
        onToggleAurora = actions::toggleAurora,
        showTimezones = features.economy.isTimezoneLayerActive,
        onToggleTimezones = actions::toggleTimezoneLayer,
        showTectonic = features.tectonic.isTectonicLayerActive,
        onToggleTectonic = actions::toggleTectonicLayer,
        showTimeMachine = controls.overlay == ExplorerOverlay.TIME_MACHINE,
        onToggleTimeMachine = actions::toggleTimeMachine,
        showMissionControl = controls.overlay == ExplorerOverlay.MISSION_CONTROL,
        onOpenMissionControl = { actions.setOverlay(ExplorerOverlay.MISSION_CONTROL) },
        onCloseMissionControl = { actions.setOverlay(null) },
        localTime = astronomy.localTime,
        utcTime = astronomy.utcTime,
        satelliteFleet = features.satellite.fleet,
        selectedSatellite = features.satellite.selectedSatellite,
        onSelectSatellite = actions::selectSatellite,
        onOpenLegend = { actions.setOverlay(ExplorerOverlay.LEGEND) },
        onOpenSearch = { actions.setOverlay(ExplorerOverlay.SEARCH) },
        onOpenSpaceWeather = { actions.setOverlay(ExplorerOverlay.SPACE_WEATHER) },
        onOpenInfo = { actions.setOverlay(ExplorerOverlay.INFO) },
        onOpenSettings = { actions.setOverlay(ExplorerOverlay.SETTINGS) },
        modifier = Modifier.align(Alignment.TopCenter),
    )

    val country = features.selectedCountry
    val hazard = features.hazards.selectedHazard
    val iss = features.iss.selectedIss
    val satellite = features.satellite.selectedSatellite
    if (country != null &&
        features.globe.showCountryDossier &&
        !features.quiz.isQuizMode &&
        !features.flight.isFlightMode &&
        hazard == null &&
        iss == null &&
        satellite == null
    ) {
        DossierHud(features, country, astronomy.sun, actions)
    }
    hazard?.let { HazardHud(it, actions) }
    iss?.let { IssHud(it, actions) }
    satellite?.let {
        SatelliteHud(
            satellite = it,
            nextPassOverhead = features.satellite.nextPassOverSelectedCountry,
            actions = actions,
            selectedCountry = country,
            isLockOn = features.satellite.isLockOnFollow,
        )
    }
    if (features.flight.isFlightMode &&
        features.flight.flightDestination != null
    ) {
        FlightHud(features, controls, actions)
    }
    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(16.dp),
    ) {
        ExplorerBottomHud(features, controls, actions)
    }
}
