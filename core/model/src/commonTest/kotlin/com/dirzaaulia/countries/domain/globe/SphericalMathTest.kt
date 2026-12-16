package com.dirzaaulia.countries.domain.globe

import com.dirzaaulia.countries.domain.country.LatLng
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SphericalMathTest {
    @Test
    fun latLngToCartesianPreservesRadiusAtKeyCoordinates() {
        val radius = 2.5
        val points =
            listOf(
                latLngToCartesian(0.0, 0.0, radius),
                latLngToCartesian(90.0, 0.0, radius),
                latLngToCartesian(-90.0, 120.0, radius),
                latLngToCartesian(-6.2, 106.8, radius),
            )
        points.forEach { p ->
            val mag = sqrt(p.x * p.x + p.y * p.y + p.z * p.z)
            assertTrue(abs(mag - radius) < 1e-6, "Expected radius $radius, got $mag")
        }
    }

    @Test
    fun yawFirstEulerCentersPositiveLatitudeViaNegativePitch() {
        val lat = 35.0
        val lng = 139.0
        val projected =
            forwardProject(
                lat = lat,
                lng = lng,
                rotationX = lat,
                rotationY = -lng,
                zoom = 1f,
                radius = 100f,
                centerX = 200f,
                centerY = 200f,
            )
        assertNotNull(projected)
        assertTrue(abs(projected.first - 200f) < 0.01f, "Expected X near 200, got ${projected.first}")
        assertTrue(abs(projected.second - 200f) < 0.01f, "Expected Y near 200, got ${projected.second}")
    }

    @Test
    fun forwardProjectCullsBackFacePoints() {
        val backFace =
            forwardProject(
                lat = 0.0,
                lng = 180.0,
                rotationX = 0.0,
                rotationY = 0.0,
                zoom = 1f,
                radius = 100f,
                centerX = 200f,
                centerY = 200f,
            )
        assertNull(backFace)
    }

    @Test
    fun isPointInPolygonDetectsInsideAndOutside() {
        val square =
            listOf(
                LatLng(-10.0, -10.0),
                LatLng(-10.0, 10.0),
                LatLng(10.0, 10.0),
                LatLng(10.0, -10.0),
            )
        assertTrue(isPointInPolygon(LatLng(0.0, 0.0), square))
        assertFalse(isPointInPolygon(LatLng(20.0, 0.0), square))
    }
}
