package com.dirzaaulia.countries.ui.solarsystem

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.solarsystem.MajorMoon
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.domain.solarsystem.PlanetaryFeature
import com.dirzaaulia.countries.domain.solarsystem.PlanetaryInteriorCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun BoxScope.GenericPlanetHudControls(
    planetId: PlanetId,
    state: GlobeState,
    scope: CoroutineScope,
    inputMode: AppInputMode,
    isSheetOpen: Boolean,
    showTimeMachine: Boolean,
    showControlsCard: Boolean,
    onToggleControlsCard: () -> Unit,
    onToggleTimeMachine: () -> Unit,
    onOpenDossier: () -> Unit,
    onOpenInterior: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMoon: (MajorMoon) -> Unit,
) {
    if (!isSheetOpen && !showTimeMachine && showControlsCard) {
        PlanetControlsCard(
            currentMode = inputMode,
            onClose = onToggleControlsCard,
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, bottom = 16.dp),
        )
    }

    if (!showTimeMachine) {
        SolarZoomControlHud(
            zoomScale = state.zoom,
            onZoomIn = { scope.launch { state.zoomIn() } },
            onZoomOut = { scope.launch { state.zoomOut() } },
            onResetZoom = { scope.launch { state.resetZoom() } },
            onResetCamera = { scope.launch { state.snapTo(0f, 0f, 1f) } },
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp),
        )

        PlanetaryActionDock(
            showTimeMachine = showTimeMachine,
            onToggleTimeMachine = onToggleTimeMachine,
            onOpenDossier = onOpenDossier,
            hasInterior = remember(planetId) { PlanetaryInteriorCatalog.getInteriorForPlanet(planetId) != null },
            onOpenInterior = onOpenInterior,
            onOpenSettings = onOpenSettings,
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = 16.dp),
        )
    }

    if (!showControlsCard && !isSheetOpen) {
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = if (showTimeMachine) 320.dp else 16.dp),
        ) {
            MajorMoonsCarousel(
                planetId = planetId,
                onMoonSelected = onSelectMoon,
            )
        }
    }
}

@Composable
internal fun GenericPlanetSheetsOverlay(
    planetId: PlanetId,
    planetName: String,
    isTextureLoaded: Boolean,
    showDossier: Boolean,
    onCloseDossier: () -> Unit,
    showInterior: Boolean,
    onCloseInterior: () -> Unit,
    selectedFeature: PlanetaryFeature?,
    onCloseFeature: () -> Unit,
    selectedMoon: MajorMoon?,
    onCloseMoon: () -> Unit,
) {
    if (showDossier) {
        PlanetaryDossierSheet(
            planetId = planetId,
            onClose = onCloseDossier,
        )
    }

    if (showInterior) {
        val interior = remember(planetId) { PlanetaryInteriorCatalog.getInteriorForPlanet(planetId) }
        if (interior != null) {
            PlanetaryInteriorSheet(
                interior = interior,
                onClose = onCloseInterior,
            )
        }
    }

    selectedFeature?.let { feature ->
        GenericPlanetFeatureSheet(
            feature = feature,
            onClose = onCloseFeature,
        )
    }

    selectedMoon?.let { moon ->
        MajorMoonDetailSheet(
            moon = moon,
            onClose = onCloseMoon,
        )
    }

    CelestialTextureLoadingOverlay(
        planetName = planetName,
        isLoading = !isTextureLoaded,
    )
}
