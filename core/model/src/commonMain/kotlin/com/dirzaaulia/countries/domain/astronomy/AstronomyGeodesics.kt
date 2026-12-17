package com.dirzaaulia.countries.domain.astronomy

import com.dirzaaulia.countries.domain.country.LatLng
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.toDegrees
import com.dirzaaulia.countries.domain.globe.toRadians
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

internal fun computeGreatCircleDistanceKm(
    p1: LatLng,
    p2: LatLng,
): Double {
    val r = 6371.0
    val dLat = (p2.lat - p1.lat).toRadians
    val dLng = (p2.lng - p1.lng).toRadians
    val a = sin(dLat / 2).pow(2) + cos(p1.lat.toRadians) * cos(p2.lat.toRadians) * sin(dLng / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

internal fun computeGreatCircleArcPoints(
    from: LatLng,
    to: LatLng,
    steps: Int,
): List<LatLng> {
    val v1 = latLngToCartesian(from.lat, from.lng, 1.0)
    val v2 = latLngToCartesian(to.lat, to.lng, 1.0)

    val dot = (v1.x * v2.x + v1.y * v2.y + v1.z * v2.z).coerceIn(-1.0, 1.0)
    val omega = acos(dot)

    if (omega < 1e-4) return listOf(from, to)

    val sinOmega = sin(omega)
    val arc = ArrayList<LatLng>(steps + 1)

    for (i in 0..steps) {
        val t = i.toDouble() / steps
        val w1 = sin((1.0 - t) * omega) / sinOmega
        val w2 = sin(t * omega) / sinOmega

        val x = w1 * v1.x + w2 * v2.x
        val y = w1 * v1.y + w2 * v2.y
        val z = w1 * v1.z + w2 * v2.z

        val norm = sqrt(x * x + y * y + z * z)
        val unitX = x / norm
        val unitY = y / norm
        val unitZ = z / norm

        val lat = asin(unitY.coerceIn(-1.0, 1.0)).toDegrees
        val lng = atan2(unitX, unitZ).toDegrees

        arc.add(LatLng(lat, lng))
    }

    return arc
}
