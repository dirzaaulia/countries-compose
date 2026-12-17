package com.dirzaaulia.countries.domain.solarsystem

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SolarKeplerianMathTest {
    @Test
    fun calculateLivePlanetPositionsCoversCatalogWithFiniteOrbitalDistances() {
        val j2000EpochMillis = 946728000000L // 2000-01-01T12:00:00Z
        val positions = SolarKeplerianMath.calculateLivePlanetPositions(j2000EpochMillis)

        assertTrue(positions.isNotEmpty(), "Expected planetary positions to be populated")
        assertEquals(
            positions.map { it.planet.id }.toSet().size,
            positions.size,
            "Expected unique planet entries",
        )

        positions.forEach { pos ->
            assertTrue(pos.xAu.isFinite(), "Non-finite xAu for ${pos.planet.id}")
            assertTrue(pos.yAu.isFinite(), "Non-finite yAu for ${pos.planet.id}")
            assertTrue(pos.zAu.isFinite(), "Non-finite zAu for ${pos.planet.id}")
            assertTrue(pos.distanceAu > 0.0, "Expected positive distanceAu for ${pos.planet.id}")
            assertTrue(pos.distanceKm > 0.0, "Expected positive distanceKm for ${pos.planet.id}")
            assertTrue(
                pos.eclipticLongitudeDeg in 0.0..360.0,
                "Ecliptic longitude out of bounds for ${pos.planet.id}: ${pos.eclipticLongitudeDeg}",
            )
        }
    }

    @Test
    fun calculateLivePlanetPositionsRespectsInnerToOuterHeliocentricOrdering() {
        val epochMillis = 1700000000000L
        val byId = SolarKeplerianMath.calculateLivePlanetPositions(epochMillis).associateBy { it.planet.id }

        val mercury = assertNotNull(byId[PlanetId.MERCURY])
        val earth = assertNotNull(byId[PlanetId.EARTH])
        val jupiter = assertNotNull(byId[PlanetId.JUPITER])
        val neptune = assertNotNull(byId[PlanetId.NEPTUNE])
        val moon = assertNotNull(byId[PlanetId.MOON])

        assertTrue(abs(earth.distanceAu - 1.0) < 0.03, "Expected Earth ~1.0 AU, got ${earth.distanceAu}")
        assertTrue(mercury.distanceAu < earth.distanceAu, "Expected Mercury closer than Earth")
        assertTrue(earth.distanceAu < jupiter.distanceAu, "Expected Earth closer than Jupiter")
        assertTrue(jupiter.distanceAu < neptune.distanceAu, "Expected Jupiter closer than Neptune")
        assertTrue(abs(moon.distanceKm - 384400.0) < 1.0, "Expected lunar distance near 384,400 km")
    }
}
