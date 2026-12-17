package com.dirzaaulia.countries.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dirzaaulia.countries.domain.astronomy.FinancialMarket
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.domain.tectonic.Earthquake
import com.dirzaaulia.countries.domain.tectonic.TectonicPlate
import com.dirzaaulia.countries.ui.comparison.ComparisonUiState
import com.dirzaaulia.countries.ui.comparison.CountryComparisonSheet
import com.dirzaaulia.countries.ui.components.MinimalistCloseButton
import com.dirzaaulia.countries.ui.economy.GlobalMarketSheet
import com.dirzaaulia.countries.ui.economy.GlobalTimezoneSheet
import com.dirzaaulia.countries.ui.hazards.EarthquakeDetailSheet
import com.dirzaaulia.countries.ui.hazards.TectonicPlateSheet
import com.dirzaaulia.countries.ui.hud.CountrySearchSheet
import com.dirzaaulia.countries.ui.solarsystem.SolarSystemView

@Composable
internal fun AppSecondarySheetsOverlay(
    isSheetOpen: Boolean,
    currentTimeMillis: Long,
    countries: List<Country>,
    showComparisonSheet: Boolean,
    comparisonUiState: ComparisonUiState,
    onCloseComparison: () -> Unit,
    onSwapComparison: () -> Unit,
    onSelectSlotForPicker: (Int) -> Unit,
    showCountrySelectorForSlot: Int?,
    onSelectPickerCountry: (Country) -> Unit,
    onCloseCountryPicker: () -> Unit,
    showTimezoneSheet: Boolean,
    selectedMeridianOffset: Int?,
    onCloseTimezoneSheet: () -> Unit,
    onSelectTimezoneCountry: (Country) -> Unit,
    showMarketSheet: Boolean,
    activeMarkets: List<FinancialMarket>,
    markets: List<FinancialMarket>,
    onCloseMarketSheet: () -> Unit,
    onFlyToMarket: ((FinancialMarket) -> Unit)?,
    selectedPlate: TectonicPlate?,
    onClosePlateSheet: () -> Unit,
    selectedEarthquake: Earthquake?,
    onCloseEarthquakeSheet: () -> Unit,
    onFlyToEarthquake: (Earthquake) -> Unit,
    showSolarSystem: Boolean,
    onCloseSolarSystem: () -> Unit,
    onDiveFromSolarSystem: (PlanetId, Float, Float) -> Unit,
) {
    if (showComparisonSheet && isSheetOpen) {
        CountryComparisonSheet(
            uiState = comparisonUiState,
            onClose = onCloseComparison,
            onSwap = onSwapComparison,
            onSelectSlotForPicker = onSelectSlotForPicker,
        )
    }

    if (showCountrySelectorForSlot != null && isSheetOpen) {
        CountrySearchSheet(
            countries = countries,
            onClose = onCloseCountryPicker,
            onSelectCountry = onSelectPickerCountry,
        )
    }

    if (showTimezoneSheet && selectedMeridianOffset != null && isSheetOpen) {
        GlobalTimezoneSheet(
            utcOffset = selectedMeridianOffset,
            allCountries = countries,
            onClose = onCloseTimezoneSheet,
            onSelectCountry = onSelectTimezoneCountry,
        )
    }

    if (showMarketSheet && isSheetOpen) {
        GlobalMarketSheet(
            activeMarkets = activeMarkets,
            currentUtcMillis = currentTimeMillis,
            onClose = onCloseMarketSheet,
            allMarkets = markets,
            onFlyToMarket = onFlyToMarket,
        )
    }

    if (selectedPlate != null && isSheetOpen) {
        TectonicPlateSheet(
            plate = selectedPlate,
            onClose = onClosePlateSheet,
        )
    }

    if (selectedEarthquake != null && isSheetOpen) {
        EarthquakeDetailSheet(
            earthquake = selectedEarthquake,
            onClose = onCloseEarthquakeSheet,
            onFlyToEpicenter = { _, _ ->
                onFlyToEarthquake(selectedEarthquake)
            },
        )
    }

    if (showSolarSystem && isSheetOpen) {
        SolarSystemFullscreenOverlay(
            currentTimeMillis = currentTimeMillis,
            onCloseSolarSystem = onCloseSolarSystem,
            onDiveFromSolarSystem = onDiveFromSolarSystem,
        )
    }
}

@Composable
private fun SolarSystemFullscreenOverlay(
    currentTimeMillis: Long,
    onCloseSolarSystem: () -> Unit,
    onDiveFromSolarSystem: (PlanetId, Float, Float) -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color(0xFF020408)),
    ) {
        SolarSystemView(
            currentTimeMillis = currentTimeMillis,
            onDiveToPlanet = { planetId, pitch, yaw ->
                onCloseSolarSystem()
                onDiveFromSolarSystem(planetId, pitch, yaw)
            },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 12.dp, end = 16.dp),
        ) {
            MinimalistCloseButton(onClick = onCloseSolarSystem)
        }
    }
}
