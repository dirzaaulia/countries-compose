package com.dirzaaulia.countries.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.dirzaaulia.countries.core.dynamicapi.FeatureInstallManager
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.platform.PlatformBackHandler
import com.dirzaaulia.countries.platform.isFirstLaunchOnboardingCompleted
import kotlinx.coroutines.launch

@Composable
fun PlanetaryExplorerScreen(
    features: ExplorerFeatures,
    controls: ExplorerControls,
    astronomy: ExplorerAstronomy,
    camera: GlobeState,
    moonCamera: GlobeState,
    marsCamera: GlobeState,
    activePage: Int,
    actions: ExplorerActions,
    installHostState: DynamicInstallHostState,
    installManager: FeatureInstallManager = installHostState.installManager,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = activePage > 0) {
        actions.selectPage(0)
    }

    LaunchedEffect(Unit) {
        if (!isFirstLaunchOnboardingCompleted()) {
            actions.setOverlay(ExplorerOverlay.ONBOARDING)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF03060C))) {
        ExplorerPlanetPages(
            activePage = activePage,
            features = features,
            controls = controls,
            astronomy = astronomy,
            camera = camera,
            moonCamera = moonCamera,
            marsCamera = marsCamera,
            actions = actions,
            installHostState = installHostState,
        )

        FeatureHudHost(features, controls, astronomy, activePage, actions)

        ExplorerSheets(features, controls, activePage, actions, installManager)

        ExplorerDfmOverlay(
            state = installHostState,
            onSnapCamera = { coords ->
                actions.scope.launch {
                    when (coords.planetId) {
                        PlanetId.MOON -> moonCamera.snapTo(coords.pitch, coords.yaw, moonCamera.zoom)
                        PlanetId.MARS -> marsCamera.snapTo(coords.pitch, coords.yaw, marsCamera.zoom)
                        else -> camera.snapTo(coords.pitch, coords.yaw, camera.zoom)
                    }
                }
            },
            onSelectPage = actions::selectPage,
        )
    }
}
