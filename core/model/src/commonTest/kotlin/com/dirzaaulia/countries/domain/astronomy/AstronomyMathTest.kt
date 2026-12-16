package com.dirzaaulia.countries.domain.astronomy

import com.dirzaaulia.countries.domain.country.LatLng
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertTrue

class AstronomyMathTest {
    @Test
    fun calculateSunPositionReturnsUnitVectorAndValidDeclination() {
        val epochs =
            listOf(
                1700000000000L,
                1718928000000L, // June solstice ~2024-06-21
                1734739200000L, // December solstice ~2024-12-21
            )
        epochs.forEach { epoch ->
            val sun = AstronomyMath.calculateSunPosition(epoch)
            val norm = sqrt(sun.vector.x * sun.vector.x + sun.vector.y * sun.vector.y + sun.vector.z * sun.vector.z)
            assertTrue(abs(norm - 1.0) < 1e-6, "Expected unit vector, got $norm")
            assertTrue(sun.lat in -23.5..23.5, "Declination out of range: ${sun.lat}")
            assertTrue(sun.lng in -180.0..180.0, "Subsolar longitude out of range: ${sun.lng}")
        }
    }

    @Test
    fun calculateMoonInfoReturnsBoundedOrbitalMetrics() {
        val moon = AstronomyMath.calculateMoonInfo(1700000000000L)
        assertTrue(moon.illuminatedFraction in 0.0..1.0)
        assertTrue(moon.distanceKm in 350_000.0..415_000.0)
        assertTrue(moon.moonAgeDays in 0.0..30.0)
        assertTrue(moon.distancePercent in 0f..1f)
    }

    @Test
    fun calculateGreatCircleDistanceMatchesEquatorArc() {
        val distKm =
            AstronomyMath.calculateGreatCircleDistance(
                LatLng(0.0, 0.0),
                LatLng(0.0, 90.0),
            )
        assertTrue(abs(distKm - 10_007.5) < 20.0, "Expected ~10007.5 km, got $distKm")
    }
}
