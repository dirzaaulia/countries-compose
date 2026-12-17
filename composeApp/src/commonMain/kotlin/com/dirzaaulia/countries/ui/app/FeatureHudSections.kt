package com.dirzaaulia.countries.ui.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.dirzaaulia.countries.data.restcountries.capitalName
import com.dirzaaulia.countries.domain.astronomy.SunPosition
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.domain.country.ISSTelemetry
import com.dirzaaulia.countries.domain.country.NasaNaturalEvent
import com.dirzaaulia.countries.domain.satellite.SatelliteTelemetry
import com.dirzaaulia.countries.ui.dossier.CountryDossierSheet
import com.dirzaaulia.countries.ui.flight.FlightRouteHudCard
import com.dirzaaulia.countries.ui.globe.CountryPeekBar
import com.dirzaaulia.countries.ui.globe.FloatingExplorerBar
import com.dirzaaulia.countries.ui.hazards.HazardDetailSheet
import com.dirzaaulia.countries.ui.hud.ISSTelemetryCard
import com.dirzaaulia.countries.ui.quiz.QuizHudCard
import com.dirzaaulia.countries.ui.satellite.SatelliteTelemetrySheet

@Composable
internal fun DossierHud(
    features: ExplorerFeatures,
    country: Country,
    sunPos: SunPosition,
    actions: ExplorerActions,
) {
    CountryDossierSheet(
        country = country,
        liveDetails = features.dossier.liveDetails,
        isFetchingLive = features.dossier.isFetchingLive,
        allCountries = features.globe.countries,
        onClose = {
            actions.setDossierOpen(false)
            actions.selectCountry(null)
        },
        onNextCountry = { actions.nextCountry(country) },
        onSelectCountry = { actions.selectCountry(it.id) },
        onOpenMeteorology = { actions.setOverlay(ExplorerOverlay.METEOROLOGY) },
        onOpenWorldBank = { actions.setOverlay(ExplorerOverlay.WORLD_BANK) },
        onCompareCountry = { actions.startComparison(country) },
        sunPos = sunPos,
    )
}

@Composable
internal fun HazardHud(
    hazard: NasaNaturalEvent,
    actions: ExplorerActions,
) {
    HazardDetailSheet(
        hazard,
        onClose = { actions.selectHazard(null) },
        onCenterView = {
            actions.selectHazard(null)
            actions.flyTo(hazard.lat, hazard.lng, 2.2f)
        },
    )
}

@Composable
internal fun IssHud(
    iss: ISSTelemetry,
    actions: ExplorerActions,
) {
    ISSTelemetryCard(
        iss,
        onClose = { actions.clearIss() },
        onCenterView = {
            actions.clearIss()
            actions.flyTo(iss.latitude, iss.longitude, 1.6f)
        },
    )
}

@Composable
internal fun SatelliteHud(
    satellite: SatelliteTelemetry,
    nextPassOverhead: String?,
    actions: ExplorerActions,
    selectedCountry: Country?,
    isLockOn: Boolean,
) {
    LaunchedEffect(satellite.id, selectedCountry?.id) {
        if (selectedCountry != null) {
            actions.calculateNextPassForCountry(selectedCountry.center.lat, selectedCountry.center.lng)
        }
    }

    SatelliteTelemetrySheet(
        satellite = satellite,
        nextPassOverhead = if (selectedCountry != null) nextPassOverhead else null,
        onClose = { actions.selectSatellite(null) },
        onCenterView = { actions.flyTo(satellite.lat, satellite.lng, 1.6f) },
        isLockOn = isLockOn,
        onToggleLockOn = {
            actions.toggleLockOnSatellite()
            actions.flyTo(satellite.lat, satellite.lng, 1.6f)
        },
    )
}

@Composable
internal fun FlightHud(
    features: ExplorerFeatures,
    controls: ExplorerControls,
    actions: ExplorerActions,
) {
    val origin = features.flight.flightOrigin ?: return
    val destination = features.flight.flightDestination ?: return
    FlightRouteHudCard(
        origin = origin,
        destination = destination,
        distanceKm = features.flight.flightDistanceKm,
        onRandomRoute = {
            actions.randomFlightRoute()
            actions.flyTo(origin.center.lat, origin.center.lng, 1.3f)
        },
        onClose = actions::toggleFlightMode,
        allCountries = features.globe.countries,
        isSupersonic = controls.isSupersonicFlight,
        onToggleSupersonic = actions::toggleSupersonic,
        onSelectOrigin = actions::setFlightOrigin,
        onSelectDestination = actions::setFlightDestination,
    )
}

@Composable
internal fun ExplorerBottomHud(
    features: ExplorerFeatures,
    controls: ExplorerControls,
    actions: ExplorerActions,
) {
    val country = features.selectedCountry
    val hazard = features.hazards.selectedHazard
    val iss = features.iss.selectedIss
    val flight = features.flight
    val quiz = features.quiz
    when {
        country != null &&
            !features.globe.showCountryDossier &&
            hazard == null &&
            iss == null &&
            !flight.isFlightMode -> CountryPeekHud(features, country, actions)
        quiz.isQuizMode && quiz.quizTargetCountry != null -> QuizHud(features, actions)
        country == null &&
            hazard == null &&
            iss == null &&
            !flight.isFlightMode &&
            controls.overlay != ExplorerOverlay.TIME_MACHINE -> ExplorerControlsHud(features, controls, actions)
    }
}

@Composable
private fun CountryPeekHud(
    features: ExplorerFeatures,
    country: Country,
    actions: ExplorerActions,
) {
    val details = features.dossier
    CountryPeekBar(
        country = country,
        capital =
            details.liveDetails
                ?.restCountry
                ?.capitalName
                ?.takeIf { details.selectedCountry?.id == country.id && it.isNotBlank() && it != "N/A" }
                ?: country.capital.takeIf { it.isNotBlank() && it != "N/A" },
        isLoading = details.isFetchingLive,
        onExpandDossier = { actions.setDossierOpen(true) },
    )
}

@Composable
private fun QuizHud(
    features: ExplorerFeatures,
    actions: ExplorerActions,
) {
    val quiz = features.quiz
    val target = quiz.quizTargetCountry ?: return
    QuizHudCard(
        targetCountry = target,
        score = quiz.quizScore,
        streak = quiz.quizStreak,
        feedback = quiz.quizFeedback,
        isCorrect = quiz.quizIsCorrect,
        onNextQuestion = actions::nextQuizQuestion,
        onEndQuiz = actions::toggleQuizMode,
    )
}

@Composable
private fun ExplorerControlsHud(
    features: ExplorerFeatures,
    controls: ExplorerControls,
    actions: ExplorerActions,
) {
    FloatingExplorerBar(
        onOpenSearch = { actions.setOverlay(ExplorerOverlay.SEARCH) },
        onExploreRandom = actions::randomCountry,
        showTimeMachine = controls.overlay == ExplorerOverlay.TIME_MACHINE,
        onToggleTimeMachine = actions::toggleTimeMachine,
        onOpenNasaCrisis = { actions.setOverlay(ExplorerOverlay.NASA_CRISIS) },
        isFlightMode = features.flight.isFlightMode,
        onToggleFlightMode = {
            actions.toggleFlightMode()
            features.flight.flightOrigin?.let { actions.flyTo(it.center.lat, it.center.lng, 1.3f) }
        },
        isQuizMode = features.quiz.isQuizMode,
        onToggleQuizMode = actions::toggleQuizMode,
        onOpenSpaceWeather = { actions.setOverlay(ExplorerOverlay.SPACE_WEATHER) },
        onToggleMarketCard = actions::toggleMarketCard,
        onOpenSolarSystem = { actions.setOverlay(ExplorerOverlay.SOLAR_SYSTEM) },
    )
}
