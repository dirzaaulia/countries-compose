package com.dirzaaulia.countries.ui.app

import com.dirzaaulia.countries.domain.astronomy.FinancialMarket
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.domain.tectonic.Earthquake
import com.dirzaaulia.countries.domain.tectonic.TectonicPlate

internal fun ExplorerFeatures.isAnySheetOpen(
    controls: ExplorerControls,
    page: Int,
): Boolean =
    (selectedCountry != null && globe.showCountryDossier) ||
        controls.overlay != null ||
        hazards.selectedHazard != null ||
        iss.selectedIss != null ||
        comparison.showComparisonSheet ||
        comparison.showCountrySelectorForSlot != null ||
        economy.showTimezoneSheet ||
        economy.showMarketCard ||
        tectonic.selectedPlate != null ||
        tectonic.selectedEarthquake != null

fun ExplorerActions.startComparison(
    countryA: Country,
    countryB: Country? = null,
) {
    requireFeature("comparison", "Country Comparison & True Size") {
        setDossierOpen(false)
        comparisonVm.startComparison(countryA, countryB)
        if (countryB != null) {
            flyTo(countryB.center.lat, countryB.center.lng, 2.2f)
        }
    }
}

fun ExplorerActions.setComparisonCountryA(country: Country) {
    requireFeature("comparison", "Country Comparison & True Size") {
        comparisonVm.setCountryA(country)
    }
}

fun ExplorerActions.setComparisonCountryB(country: Country) {
    requireFeature("comparison", "Country Comparison & True Size") {
        comparisonVm.setCountryB(country)
        flyTo(country.center.lat, country.center.lng, 2.2f)
    }
}

fun ExplorerActions.swapComparisonCountries() {
    requireFeature("comparison", "Country Comparison & True Size") {
        comparisonVm.swapCountries()
        features.comparison.countryA?.let { countryA ->
            flyTo(countryA.center.lat, countryA.center.lng, 2.2f)
        }
    }
}

fun ExplorerActions.closeComparison() {
    comparisonVm.setSheetOpen(false)
}

fun ExplorerActions.selectSlotForCountryPicker(slot: Int?) {
    comparisonVm.setShowCountrySelectorForSlot(slot)
}

fun ExplorerActions.toggleTimezoneLayer() {
    requireFeature("economy", "World Bank & Stock Exchanges") {
        economyVm.toggleTimezoneLayer()
    }
}

fun ExplorerActions.toggleMarketCard() {
    requireFeature("economy", "World Bank & Stock Exchanges") {
        economyVm.toggleMarketCard()
    }
}

fun ExplorerActions.toggleMarketLayer() {
    requireFeature("economy", "World Bank & Stock Exchanges") {
        economyVm.toggleMarketLayer()
    }
}

fun ExplorerActions.selectMarket(market: FinancialMarket?) {
    requireFeature("economy", "World Bank & Stock Exchanges") {
        economyVm.selectMarket(market)
    }
}

fun ExplorerActions.flyToMarket(market: FinancialMarket) {
    requireFeature("economy", "World Bank & Stock Exchanges") {
        economyVm.selectMarket(market)
        flyTo(market.lat, market.lng, 2.2f)
    }
}

fun ExplorerActions.selectMeridian(utcOffset: Int?) {
    requireFeature("economy", "World Bank & Stock Exchanges") {
        economyVm.selectMeridian(utcOffset)
    }
}

fun ExplorerActions.closeTimezoneSheet() = economyVm.setSheetOpen(false)

fun ExplorerActions.updateTimezoneTime(epochMillis: Long) = economyVm.updateTime(epochMillis)

fun ExplorerActions.toggleTectonicLayer() {
    requireFeature("hazards", "Geology Hazards & NASA Crisis") {
        hazardsVm.toggleTectonicLayer()
    }
}

fun ExplorerActions.selectPlate(plate: TectonicPlate?) {
    requireFeature("hazards", "Geology Hazards & NASA Crisis") {
        hazardsVm.selectPlate(plate)
    }
}

fun ExplorerActions.selectEarthquake(quake: Earthquake?) {
    requireFeature("hazards", "Geology Hazards & NASA Crisis") {
        hazardsVm.selectEarthquake(quake)
    }
}

fun ExplorerActions.flyToEarthquake(quake: Earthquake) {
    requireFeature("hazards", "Geology Hazards & NASA Crisis") {
        hazardsVm.selectEarthquake(quake)
        flyTo(quake.lat, quake.lng, 2.2f)
    }
}

fun ExplorerActions.setMinMagnitude(mag: Double) {
    requireFeature("hazards", "Geology Hazards & NASA Crisis") {
        hazardsVm.setMinMagnitude(mag)
    }
}
