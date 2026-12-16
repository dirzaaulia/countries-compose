package com.dirzaaulia.countries.ui.solarsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import com.dirzaaulia.countries.domain.solarsystem.LivePlanetPosition
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.domain.solarsystem.SolarCameraState
import com.dirzaaulia.countries.domain.solarsystem.SolarKeplerianMath
import com.dirzaaulia.countries.domain.solarsystem.findPlanetAtScreenPos
import kotlinx.coroutines.launch

@Composable
fun SolarSystemView(
    currentTimeMillis: Long,
    onDiveToPlanet: (PlanetId, Float, Float) -> Unit,
    isFeatureInstalled: (PlanetId) -> Boolean = { true },
    showControlsCard: Boolean = true,
    onToggleControlsCard: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val diveController = remember { SolarDiveController() }
    val livePositions =
        remember(currentTimeMillis) {
            SolarKeplerianMath.calculateLivePlanetPositions(currentTimeMillis)
        }

    var zoomFactor by remember { mutableFloatStateOf(1.0f) }
    var tiltAngleX by remember { mutableFloatStateOf(52f) }
    var rotationZ by remember { mutableFloatStateOf(0f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var selectedPlanet by remember { mutableStateOf<LivePlanetPosition?>(null) }
    var previousPlanet by remember { mutableStateOf<LivePlanetPosition?>(null) }
    var dossierPlanetId by remember { mutableStateOf<PlanetId?>(null) }

    val (starTwinkle, coronaPhase) = rememberSolarShimmer()
    val targetPos = livePositions.find { it.planet.id == diveController.targetPlanet } ?: selectedPlanet
    val progress = diveController.diveProgress.value

    val triggerDive: (PlanetId) -> Unit = { planetId ->
        val installed = isFeatureInstalled(planetId)
        selectedPlanet = null
        if (installed) {
            scope.launch {
                diveController.executeDive(
                    fromPlanet = previousPlanet?.planet?.id,
                    toPlanet = planetId,
                    onStartHandoff = { onDiveToPlanet(it, tiltAngleX, rotationZ) },
                    onComplete = { onDiveToPlanet(it, tiltAngleX, rotationZ) },
                )
            }
        } else {
            onDiveToPlanet(planetId, tiltAngleX, rotationZ)
        }
    }

    SolarSystemContent(
        livePositions = livePositions,
        selectedPlanet = selectedPlanet,
        dossierPlanetId = dossierPlanetId,
        targetPos = targetPos,
        cameraState =
            SolarCameraState(
                pivotTarget = selectedPlanet?.planet?.id ?: PlanetId.SUN,
                yawDeg = rotationZ,
                pitchDeg = tiltAngleX,
                zoomScale = zoomFactor * (1.0f + progress * 28.0f),
                panOffset = panOffset,
                flightProgress = progress,
            ),
        starTwinkle = starTwinkle,
        coronaPhase = coronaPhase,
        onOrbit = { rot ->
            rotationZ = (rotationZ + rot.x * 0.45f) % 360f
            tiltAngleX = (tiltAngleX - rot.y * 0.35f).coerceIn(10f, 85f)
        },
        onPan = { pan -> panOffset += pan },
        onZoom = { factor -> zoomFactor = (zoomFactor * factor).coerceIn(0.25f, 6.0f) },
        onResetZoom = { zoomFactor = 1.0f },
        onResetCamera = {
            zoomFactor = 1.0f
            tiltAngleX = 52f
            rotationZ = 0f
            panOffset = Offset.Zero
            selectedPlanet = null
        },
        onSelectPlanet = { selectedPlanet = it },
        onTapPos = { tapOffset, canvasSize, isDouble ->
            val clicked =
                findPlanetAtScreenPos(
                    tapOffset = tapOffset,
                    canvasSize = canvasSize,
                    planets = livePositions,
                    selectedPlanet = selectedPlanet,
                    zoomFactor = zoomFactor,
                    tiltAngleX = tiltAngleX,
                    rotationZ = rotationZ,
                    panOffset = panOffset,
                )
            if (clicked != null) {
                previousPlanet = selectedPlanet
                selectedPlanet = clicked
                if (isDouble) triggerDive(clicked.planet.id)
            } else if (!isDouble) {
                selectedPlanet = null
            }
        },
        onDiveToPlanet = triggerDive,
        onOpenDossier = { dossierPlanetId = it },
        isFeatureInstalled = isFeatureInstalled,
        showControlsCard = showControlsCard,
        onToggleControlsCard = onToggleControlsCard,
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}
