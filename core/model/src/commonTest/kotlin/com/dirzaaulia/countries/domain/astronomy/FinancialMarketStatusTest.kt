package com.dirzaaulia.countries.domain.astronomy

import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FinancialMarketStatusTest {
    private val londonMarket =
        FinancialMarket(
            id = "lse",
            city = "London",
            countryIso2 = "GB",
            exchange = "LSE",
            utcOffsetHours = 0.0,
            openHourLocal = 8.0,
            closeHourLocal = 16.5,
            lat = 51.5074,
            lng = -0.1278,
        )

    private val newYorkMarket =
        FinancialMarket(
            id = "nyse",
            city = "New York",
            countryIso2 = "US",
            exchange = "NYSE",
            utcOffsetHours = -5.0,
            openHourLocal = 9.5,
            closeHourLocal = 16.0,
            lat = 40.7128,
            lng = -74.0060,
        )

    @Test
    fun calculateMarketStatusTransitionsAcrossPreOpenOpenAndClosed() {
        assertEquals(MarketStatus.OPENING_SOON, calculateMarketStatus(londonMarket, utcHour = 7.25))
        assertEquals(MarketStatus.OPEN, calculateMarketStatus(londonMarket, utcHour = 8.0))
        assertEquals(MarketStatus.OPEN, calculateMarketStatus(londonMarket, utcHour = 12.0))
        assertEquals(MarketStatus.CLOSED, calculateMarketStatus(londonMarket, utcHour = 16.5))
        assertEquals(MarketStatus.CLOSED, calculateMarketStatus(londonMarket, utcHour = 6.5))
    }

    @Test
    fun calculateActiveMarketOverlapDetectsLondonNewYorkOverlapWindow() {
        val overlap =
            calculateActiveMarketOverlap(
                utcHour = 15.0,
                markets = listOf(londonMarket, newYorkMarket),
            )
        assertEquals(listOf("lse", "nyse"), overlap.map { it.id })
        assertEquals("London & New Overlap Active", calculateActiveOverlapName(overlap))
    }

    @Test
    fun calculateActiveOverlapNameHandlesEmptyAndSingleSessions() {
        assertEquals("No Active Exchanges", calculateActiveOverlapName(emptyList()))
        assertEquals("London Session Active", calculateActiveOverlapName(listOf(londonMarket)))
    }

    @Test
    fun calculateTwilightPhaseClassifiesDayTwilightAndNightCorrectly() {
        val sunAtEquatorPrimeMeridian = latLngToCartesian(0.0, 0.0, 1.0)
        assertEquals(TwilightPhase.DAY, calculateTwilightPhase(0.0, 0.0, sunAtEquatorPrimeMeridian))
        assertEquals(TwilightPhase.GOLDEN_HOUR, calculateTwilightPhase(0.0, 90.0, sunAtEquatorPrimeMeridian))
        assertEquals(TwilightPhase.BLUE_HOUR, calculateTwilightPhase(0.0, 95.0, sunAtEquatorPrimeMeridian))
        assertEquals(TwilightPhase.NIGHT, calculateTwilightPhase(0.0, 180.0, sunAtEquatorPrimeMeridian))
        assertTrue(MAJOR_FINANCIAL_MARKETS.isNotEmpty())
    }
}
