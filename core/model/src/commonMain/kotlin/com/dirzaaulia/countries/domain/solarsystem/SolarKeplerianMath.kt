package com.dirzaaulia.countries.domain.solarsystem

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object SolarKeplerianMath {
    private const val KM_PER_AU = 149597870.7

    private val J2000_ELEMENTS: Map<PlanetId, KeplerianOrbitElements> = J2000_KEPLERIAN_ELEMENTS

    fun calculateLivePlanetPositions(epochMillis: Long): List<LivePlanetPosition> {
        val julianDate = 2440587.5 + (epochMillis / 86400000.0)
        val centuriesSinceJ2000 = (julianDate - 2451545.0) / 36525.0

        val earthElements = J2000_ELEMENTS[PlanetId.EARTH]!!
        val earthPos = computeLivePosition(PlanetaryCatalog.EARTH, earthElements, centuriesSinceJ2000)

        return PlanetaryCatalog.ALL_PLANETS.map { planet ->
            if (planet.id == PlanetId.MOON) {
                computeMoonLivePosition(planet, earthPos, centuriesSinceJ2000)
            } else {
                val elements = J2000_ELEMENTS[planet.id] ?: J2000_ELEMENTS[PlanetId.EARTH]!!
                computeLivePosition(planet, elements, centuriesSinceJ2000)
            }
        }
    }

    private fun computeMoonLivePosition(
        moon: PlanetOrbitalData,
        earthPos: LivePlanetPosition,
        t: Double,
    ): LivePlanetPosition {
        val daysSinceJ2000 = t * 36525.0
        val moonAngleRad = (daysSinceJ2000 * (2.0 * PI / 27.32166)) % (2.0 * PI)
        val visSeparationAu = 0.12
        val dx = cos(moonAngleRad) * visSeparationAu
        val dy = sin(moonAngleRad) * visSeparationAu
        val dz = sin(moonAngleRad * 0.5) * (visSeparationAu * 0.09)

        return LivePlanetPosition(
            planet = moon,
            xAu = earthPos.xAu + dx,
            yAu = earthPos.yAu + dy,
            zAu = earthPos.zAu + dz,
            distanceAu = 0.00257,
            distanceKm = 384400.0,
            trueAnomalyDeg = (moonAngleRad * 180.0 / PI) % 360.0,
            eclipticLongitudeDeg = (earthPos.eclipticLongitudeDeg + moonAngleRad * 180.0 / PI) % 360.0,
        )
    }

    private fun computeLivePosition(
        planet: PlanetOrbitalData,
        elements: KeplerianOrbitElements,
        t: Double,
    ): LivePlanetPosition {
        val a = elements.semiMajorAxisAu + elements.rateSemiMajorAxisAu * t
        val e = elements.eccentricity + elements.rateEccentricity * t
        val inc = (elements.inclinationDeg + elements.rateInclinationDeg * t) * (PI / 180.0)
        val l = (elements.meanLongitudeDeg + elements.rateMeanLongitudeDeg * t) % 360.0
        val p = (elements.longitudeOfPerihelionDeg + elements.rateLongitudeOfPerihelionDeg * t) % 360.0
        val node = (elements.longitudeOfAscendingNodeDeg + elements.rateLongitudeOfAscendingNodeDeg * t) % 360.0

        val nodeRad = node * (PI / 180.0)
        val omegaRad = (p - node) * (PI / 180.0)

        var mDeg = (l - p) % 360.0
        if (mDeg < 0) mDeg += 360.0
        val mRad = mDeg * (PI / 180.0)

        var eccentricAnomaly = mRad
        for (i in 0..4) {
            val delta = (eccentricAnomaly - e * sin(eccentricAnomaly) - mRad) / (1.0 - e * cos(eccentricAnomaly))
            eccentricAnomaly -= delta
        }

        val xOrb = a * (cos(eccentricAnomaly) - e)
        val yOrb = a * sqrt(1.0 - e * e) * sin(eccentricAnomaly)
        val r = sqrt(xOrb * xOrb + yOrb * yOrb)

        val cosO = cos(omegaRad)
        val sinO = sin(omegaRad)
        val cosN = cos(nodeRad)
        val sinN = sin(nodeRad)
        val cosI = cos(inc)
        val sinI = sin(inc)

        val xEcl = xOrb * (cosO * cosN - sinO * sinN * cosI) - yOrb * (sinO * cosN + cosO * sinN * cosI)
        val yEcl = xOrb * (cosO * sinN + sinO * cosN * cosI) - yOrb * (sinO * sinN - cosO * cosN * cosI)
        val zEcl = xOrb * (sinO * sinI) + yOrb * (cosO * sinI)

        val trueAnomaly = atan2(yOrb, xOrb) * (180.0 / PI)
        val eclipticLon = (atan2(yEcl, xEcl) * (180.0 / PI) + 360.0) % 360.0

        return LivePlanetPosition(
            planet = planet,
            xAu = xEcl,
            yAu = yEcl,
            zAu = zEcl,
            distanceAu = r,
            distanceKm = r * KM_PER_AU,
            trueAnomalyDeg = trueAnomaly,
            eclipticLongitudeDeg = eclipticLon,
        )
    }

    fun computeOrbitPoints(
        planetId: PlanetId,
        steps: Int = 64,
    ): List<Pair<Double, Double>> {
        if (planetId == PlanetId.MOON) {
            val visSeparationAu = 0.12
            return (0..steps).map { i ->
                val angle = (i.toDouble() / steps) * 2.0 * PI
                (cos(angle) * visSeparationAu) to (sin(angle) * visSeparationAu)
            }
        }
        val elements = J2000_ELEMENTS[planetId] ?: return emptyList()
        val a = elements.semiMajorAxisAu
        val e = elements.eccentricity
        val pRad = elements.longitudeOfPerihelionDeg * (PI / 180.0)
        val b = a * sqrt(1.0 - e * e)
        val c = a * e

        return (0..steps).map { i ->
            val angle = (i.toDouble() / steps) * 2.0 * PI
            val x0 = a * cos(angle) - c
            val y0 = b * sin(angle)
            val rotX = x0 * cos(pRad) - y0 * sin(pRad)
            val rotY = x0 * sin(pRad) + y0 * cos(pRad)
            rotX to rotY
        }
    }
}
