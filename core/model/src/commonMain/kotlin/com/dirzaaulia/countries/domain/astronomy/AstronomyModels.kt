package com.dirzaaulia.countries.domain.astronomy

import com.dirzaaulia.countries.domain.globe.Point3D
import com.dirzaaulia.countries.domain.globe.toDegrees
import com.dirzaaulia.countries.domain.globe.toRadians
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin

data class SunPosition(
    val lat: Double,
    val lng: Double,
    val vector: Point3D,
)

data class MoonInfo(
    val lat: Double,
    val lng: Double,
    val phaseAngle: Double,
    val subsolarLatitude: Double,
    val librationLatitude: Double,
    val librationLongitude: Double,
    val illuminatedFraction: Double,
    val phaseName: String,
    val phaseEmoji: String,
    val distanceKm: Double,
    val moonAgeDays: Double,
    val lightTravelSec: Double,
    val isSupermoon: Boolean,
    val distancePercent: Float,
)

data class LunarOrientation(
    val subsolarLatitude: Double,
    val librationLatitude: Double,
    val librationLongitude: Double,
)

fun calculateLunarOrientation(
    d: Double,
    eclipticLng: Double,
    eclipticLat: Double,
    argLatitude: Double,
    sunEclipticLng: Double,
): LunarOrientation {
    val meanNode = (125.044 - 0.0529537 * d) % 360.0
    val iDeg = 1.543
    val iRad = iDeg.toRadians

    val nodeRad = meanNode.toRadians
    val eclLngRad = eclipticLng.toRadians
    val eclLatRad = eclipticLat.toRadians

    val sinSubLat = sin(eclLatRad) * cos(iRad) - cos(eclLatRad) * sin(iRad) * sin(eclLngRad - nodeRad)
    val subsolarLat = asin(sinSubLat.coerceIn(-1.0, 1.0)).toDegrees

    val libLat = (eclipticLat - subsolarLat) * 0.5
    val libLng = 5.7 * sin(argLatitude.toRadians)

    return LunarOrientation(
        subsolarLatitude = subsolarLat,
        librationLatitude = libLat,
        librationLongitude = libLng,
    )
}
