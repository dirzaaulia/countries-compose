package com.dirzaaulia.countries.ui.solarsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.dirzaaulia.countries.domain.solarsystem.LivePlanetPosition
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.domain.solarsystem.SolarCameraState
import com.dirzaaulia.countries.platform.isWasmTarget

@Composable
internal fun rememberSolarShimmer(): Pair<Float, Float> {
    val transition = rememberInfiniteTransition(label = "solarCosmicShimmer")
    val starTwinkle by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "starTwinkle",
    )
    val coronaPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
        label = "coronaPhase",
    )
    return Pair(starTwinkle, coronaPhase)
}

@Composable
internal fun SolarSystemContent(
    livePositions: List<LivePlanetPosition>,
    selectedPlanet: LivePlanetPosition?,
    dossierPlanetId: PlanetId?,
    targetPos: LivePlanetPosition?,
    cameraState: SolarCameraState,
    starTwinkle: Float,
    coronaPhase: Float,
    onOrbit: (Offset) -> Unit,
    onPan: (Offset) -> Unit,
    onZoom: (Float) -> Unit,
    onResetZoom: () -> Unit,
    onResetCamera: () -> Unit,
    onSelectPlanet: (LivePlanetPosition?) -> Unit,
    onTapPos: (Offset, IntSize, Boolean) -> Unit,
    onDiveToPlanet: (PlanetId) -> Unit,
    onOpenDossier: (PlanetId?) -> Unit,
    isFeatureInstalled: (PlanetId) -> Boolean = { true },
    showControlsCard: Boolean = true,
    onToggleControlsCard: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var inputMode by remember { mutableStateOf(if (isWasmTarget) AppInputMode.MOUSE_KEYBOARD else AppInputMode.TOUCH) }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color(0xFF020408))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            detectInputModeFromPointer(event)?.let { inputMode = it }
                        }
                    }
                }.pointerInput(Unit) {
                    solarSystemGestures(
                        onOrbit = onOrbit,
                        onPan = onPan,
                        onZoom = onZoom,
                        onDoubleTap = { onTapPos(it, size, true) },
                        onTap = { onTapPos(it, size, false) },
                    )
                },
    ) {
        SolarOrbitCanvas(
            planets = livePositions,
            selectedPlanet = targetPos,
            cameraState = cameraState,
            starTwinkle = starTwinkle,
            coronaPhase = coronaPhase,
            modifier = Modifier.fillMaxSize(),
        )

        SolarHeaderButtons(
            showControlsCard = showControlsCard,
            onToggleControlsCard = onToggleControlsCard,
            onOpenSettings = onOpenSettings,
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 12.dp, end = 16.dp),
        )

        SolarPlanetTelemetrySheet(
            livePlanet = selectedPlanet,
            isFeatureInstalled = selectedPlanet?.let { isFeatureInstalled(it.planet.id) } ?: true,
            onClose = { onSelectPlanet(null) },
            onDiveToPlanet = onDiveToPlanet,
            onOpenDossier = { onOpenDossier(it) },
        )

        PlanetaryDossierSheet(planetId = dossierPlanetId, onClose = { onOpenDossier(null) })

        if (selectedPlanet == null && dossierPlanetId == null) {
            if (showControlsCard) {
                PlanetControlsCard(
                    currentMode = inputMode,
                    onClose = onToggleControlsCard,
                    modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(start = 16.dp, bottom = 16.dp),
                )
            }

            SolarZoomControlHud(
                zoomScale = cameraState.zoomScale,
                onZoomIn = { onZoom(1.25f) },
                onZoomOut = { onZoom(0.8f) },
                onResetZoom = onResetZoom,
                onResetCamera = onResetCamera,
                modifier = Modifier.align(Alignment.CenterEnd).navigationBarsPadding().padding(end = 16.dp),
            )
        }
    }
}

@Composable
private fun SolarHeaderButtons(
    showControlsCard: Boolean,
    onToggleControlsCard: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onToggleControlsCard,
            shape = CircleShape,
            color = if (showControlsCard) Color(0xFF38BDF8).copy(alpha = 0.25f) else Color(0xF209111E),
            border = BorderStroke(1.dp, if (showControlsCard) Color(0xFF38BDF8) else Color(0x5538BDF8)),
            shadowElevation = 8.dp,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Outlined.TouchApp,
                    contentDescription = "Controls Guide",
                    tint = if (showControlsCard) Color(0xFF38BDF8) else Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Surface(
            onClick = onOpenSettings,
            shape = CircleShape,
            color = Color(0xF209111E),
            border = BorderStroke(1.dp, Color(0x5538BDF8)),
            shadowElevation = 8.dp,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Module Settings",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
