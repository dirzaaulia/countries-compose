package com.dirzaaulia.countries.ui.globe

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import com.dirzaaulia.countries.domain.astronomy.AstronomyMath
import com.dirzaaulia.countries.domain.astronomy.FinancialMarket
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.domain.country.ISSTelemetry
import com.dirzaaulia.countries.domain.country.LatLng
import com.dirzaaulia.countries.domain.country.NasaNaturalEvent
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.globe.Point3D
import com.dirzaaulia.countries.domain.globe.isPointInPolygon
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.domain.globe.toDegrees
import com.dirzaaulia.countries.domain.globe.toRadians
import com.dirzaaulia.countries.domain.satellite.SatelliteTelemetry
import com.dirzaaulia.countries.platform.currentEpochMillis
import com.dirzaaulia.countries.platform.isWasmTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal class GlobeGestureCallbacks(
    val getCountries: () -> List<Country>,
    val getHazards: () -> List<NasaNaturalEvent>,
    val getIssTelemetry: () -> ISSTelemetry?,
    val getIssScreenPos: () -> Offset?,
    val getSatelliteFleet: () -> List<SatelliteTelemetry>,
    val getShowSatellites: () -> Boolean,
    val getShowHazards: () -> Boolean,
    val getIsMarketLayerActive: () -> Boolean,
    val getMarkets: () -> List<FinancialMarket>,
    val onCountrySelected: (String?) -> Unit,
    val onHazardSelected: (NasaNaturalEvent) -> Unit,
    val onIssSelected: (ISSTelemetry) -> Unit,
    val onSatelliteSelected: (SatelliteTelemetry?) -> Unit,
    val onMarketSelected: (FinancialMarket?) -> Unit,
    val onZoomOutToSolarSystem: () -> Unit,
    val onManualDragStart: () -> Unit,
)

internal fun Modifier.globeInteractionGestures(
    state: GlobeState,
    scope: CoroutineScope,
    isSheetOpen: Boolean,
    hasCountries: Boolean,
    callbacks: GlobeGestureCallbacks,
): Modifier {
    var lastPanDelta = Offset.Zero
    var lastPanTime = 0L

    return this
        .then(
            if (!isSheetOpen) {
                Modifier.pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Scroll) {
                                val delta =
                                    event.changes
                                        .firstOrNull()
                                        ?.scrollDelta
                                        ?.y ?: 0f
                                if (delta != 0f) {
                                    val factor = if (delta < 0) 1.15f else 0.87f
                                    scope.launch { state.snapZoom(state.zoom * factor) }
                                }
                            }
                        }
                    }
                }
            } else {
                Modifier
            },
        ).pointerInput(hasCountries) {
            detectTapGestures(
                onDoubleTap = {
                    scope.launch {
                        state.stopAnimations()
                        state.animateZoom(if (state.zoom > 1.4f) 1.0f else 2.2f)
                    }
                },
                onTap = { offset -> handleGlobeTap(offset, size, state, callbacks) },
            )
        }.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                state.setDragging(true)
                callbacks.onManualDragStart()
                lastPanDelta = Offset.Zero
                lastPanTime = 0L
                try {
                    do {
                        val event = awaitPointerEvent()
                    } while (event.changes.any { it.pressed })
                } finally {
                    state.setDragging(false)
                    val elapsed = currentEpochMillis() - lastPanTime
                    if (elapsed in 1..80 && (lastPanDelta.x != 0f || lastPanDelta.y != 0f)) {
                        val vx = -lastPanDelta.x * (0.45f / state.zoom * 60f)
                        val vy = -lastPanDelta.y * (0.35f / state.zoom * 60f)
                        scope.launch { state.fling(vx, vy) }
                    }
                }
            }
        }.pointerInput(Unit) {
            detectTransformGestures(panZoomLock = false) { _, pan, zoomChange, _ ->
                lastPanDelta = pan
                lastPanTime = currentEpochMillis()
                if (isWasmTarget && zoomChange < 0.98f && state.zoom <= 0.65f) {
                    callbacks.onZoomOutToSolarSystem()
                }
                scope.launch {
                    state.stopAnimations()
                    val newY = (state.rotationY - pan.x * (0.45f / state.zoom)) % 360f
                    val newX = (state.rotationX - pan.y * (0.35f / state.zoom)).coerceIn(-89f, 89f)
                    val newZoom = if (zoomChange != 1.0f) state.zoom * zoomChange else null
                    state.snapTo(newX, newY, newZoom)
                }
            }
        }
}

private fun handleGlobeTap(
    offset: Offset,
    canvasSize: IntSize,
    state: GlobeState,
    callbacks: GlobeGestureCallbacks,
) {
    val canvasCenter = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
    val currentRadius = minOf(canvasSize.width, canvasSize.height) * 0.38f * state.zoom
    val dx = (offset.x - canvasCenter.x).toDouble()
    val dy = (offset.y - canvasCenter.y).toDouble()
    val d2 = dx * dx + dy * dy

    val telemetry = callbacks.getIssTelemetry()
    val issPos = callbacks.getIssScreenPos()
    if (callbacks.getShowSatellites() && telemetry != null && issPos != null) {
        val distSq = (offset.x - issPos.x) * (offset.x - issPos.x) + (offset.y - issPos.y) * (offset.y - issPos.y)
        if (distSq <= 48f * 48f) {
            callbacks.onIssSelected(telemetry)
            return
        }
    }

    if (d2 > currentRadius * currentRadius) {
        callbacks.onCountrySelected(null)
        return
    }

    val dz = sqrt(currentRadius * currentRadius - d2)
    val radX = (-state.rotationX.toDouble()).toRadians
    val radY = (-state.rotationY.toDouble()).toRadians
    val p = rotateY(rotateX(Point3D(dx, -dy, dz), cos(radX), sin(radX)), cos(radY), sin(radY))
    val tappedLatLng = LatLng(atan2(p.y, sqrt(p.x * p.x + p.z * p.z)).toDegrees, atan2(p.x, p.z).toDegrees)

    if (callbacks.getShowSatellites()) {
        callbacks
            .getSatelliteFleet()
            .find {
                AstronomyMath.calculateGreatCircleDistance(tappedLatLng, LatLng(it.lat, it.lng)) < 1200.0
            }?.let {
                callbacks.onSatelliteSelected(it)
                return
            }
        if (telemetry != null && AstronomyMath.calculateGreatCircleDistance(tappedLatLng, LatLng(telemetry.latitude, telemetry.longitude)) < 1000.0) {
            callbacks.onIssSelected(telemetry)
            return
        }
    }

    if (callbacks.getShowHazards()) {
        callbacks
            .getHazards()
            .find {
                AstronomyMath.calculateGreatCircleDistance(tappedLatLng, LatLng(it.lat, it.lng)) < 600.0
            }?.let {
                callbacks.onHazardSelected(it)
                return
            }
    }

    if (callbacks.getIsMarketLayerActive()) {
        callbacks
            .getMarkets()
            .find {
                AstronomyMath.calculateGreatCircleDistance(tappedLatLng, LatLng(it.lat, it.lng)) < 800.0
            }?.let {
                callbacks.onMarketSelected(it)
                return
            }
    }

    val clickedCountry =
        callbacks.getCountries().find { country ->
            country.boundingBox.contains(tappedLatLng) &&
                country.polygons.any { poly -> isPointInPolygon(tappedLatLng, poly) }
        }
    callbacks.onCountrySelected(clickedCountry?.id)
}
