package com.dirzaaulia.countries.ui.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirzaaulia.countries.domain.astronomy.AstronomyMath
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.ui.mars.MarsView
import com.dirzaaulia.countries.ui.moon.MoonView
import com.dirzaaulia.countries.ui.solarsystem.GenericPlanetView
import com.dirzaaulia.countries.ui.solarsystem.SolarSystemView
import kotlinx.coroutines.launch

@Composable
fun ExplorerPlanetPages(
    activePage: Int,
    features: ExplorerFeatures,
    controls: ExplorerControls,
    astronomy: ExplorerAstronomy,
    camera: GlobeState,
    moonCamera: GlobeState,
    marsCamera: GlobeState,
    actions: ExplorerActions,
    installHostState: DynamicInstallHostState,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = activePage,
        transitionSpec = {
            if (initialState == 0 && targetState > 0) {
                (fadeIn(tween(800, easing = LinearEasing)) + scaleIn(initialScale = 0.95f, animationSpec = tween(800))) togetherWith
                    (fadeOut(tween(800, easing = LinearEasing)) + scaleOut(targetScale = 1.12f, animationSpec = tween(800)))
            } else if (initialState > 0 && targetState == 0) {
                (fadeIn(tween(600, easing = LinearEasing)) + scaleIn(initialScale = 1.08f, animationSpec = tween(600))) togetherWith
                    (fadeOut(tween(600, easing = LinearEasing)) + scaleOut(targetScale = 0.95f, animationSpec = tween(600)))
            } else {
                fadeIn(tween(400)) togetherWith fadeOut(tween(400))
            }
        },
        label = "spaceContinuumTransition",
        modifier = modifier.fillMaxSize(),
    ) { page ->
        when (page) {
            0 ->
                SolarSystemView(
                    currentTimeMillis = controls.currentTimeMillis,
                    isFeatureInstalled = { planetId ->
                        val fid = requiredFeatureForPlanet(planetId)
                        fid == null || installHostState.installManager.isFeatureInstalled(fid)
                    },
                    showControlsCard = controls.showControlsGuide,
                    onToggleControlsCard = actions::toggleControlsGuide,
                    onOpenSettings = { actions.setOverlay(ExplorerOverlay.SETTINGS) },
                    onDiveToPlanet = { planetId, pitch, yaw ->
                        handlePlanetDive(
                            planetId = planetId,
                            pitch = pitch,
                            yaw = yaw,
                            actions = actions,
                            installHostState = installHostState,
                            moonCamera = moonCamera,
                            marsCamera = marsCamera,
                            camera = camera,
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                )

            1 -> ExplorerGlobe(features, controls, astronomy, camera, page, actions)

            2 ->
                MoonView(
                    moonInfo = astronomy.moon,
                    modifier = Modifier.fillMaxSize(),
                    onBackToSolarSystem = { actions.selectPage(0) },
                    eclipseFeed = features.globe.eclipseFeed,
                    isEclipseFeedLoading = features.globe.isEclipseFeedLoading,
                    showTimeMachine = controls.overlay == ExplorerOverlay.TIME_MACHINE,
                    onToggleTimeMachine = { actions.toggleTimeMachine() },
                    showControlsCard = controls.showControlsGuide,
                    onToggleControlsCard = actions::toggleControlsGuide,
                    onOpenSettings = { actions.setOverlay(ExplorerOverlay.SETTINGS) },
                    isPageActive = true,
                    state = moonCamera,
                )

            3 ->
                MarsView(
                    state = marsCamera,
                    modifier = Modifier.fillMaxSize(),
                    onBackToSolarSystem = { actions.selectPage(0) },
                    sunPosition = astronomy.sun,
                    showTimeMachine = controls.overlay == ExplorerOverlay.TIME_MACHINE,
                    onToggleTimeMachine = { actions.toggleTimeMachine() },
                    showControlsCard = controls.showControlsGuide,
                    onToggleControlsCard = actions::toggleControlsGuide,
                    onOpenSettings = { actions.setOverlay(ExplorerOverlay.SETTINGS) },
                    isPageActive = true,
                )

            else ->
                RenderGenericPlanetPage(
                    page = page,
                    camera = camera,
                    currentTimeMillis = controls.currentTimeMillis,
                    showTimeMachine = controls.overlay == ExplorerOverlay.TIME_MACHINE,
                    showControlsGuide = controls.showControlsGuide,
                    actions = actions,
                )
        }
    }
}

private fun requiredFeatureForPlanet(planetId: PlanetId): String? =
    when (planetId) {
        PlanetId.MARS -> "mars"
        PlanetId.MOON -> "moon"
        PlanetId.MERCURY, PlanetId.VENUS, PlanetId.JUPITER, PlanetId.SATURN, PlanetId.URANUS, PlanetId.NEPTUNE -> "deepspace"
        else -> null
    }

private fun handlePlanetDive(
    planetId: PlanetId,
    pitch: Float,
    yaw: Float,
    actions: ExplorerActions,
    installHostState: DynamicInstallHostState,
    moonCamera: GlobeState,
    marsCamera: GlobeState,
    camera: GlobeState,
) {
    val targetPage =
        when (planetId) {
            PlanetId.EARTH -> 1
            PlanetId.MOON -> 2
            PlanetId.MARS -> 3
            PlanetId.MERCURY -> 4
            PlanetId.VENUS -> 5
            PlanetId.JUPITER -> 6
            PlanetId.SATURN -> 7
            PlanetId.URANUS -> 8
            PlanetId.NEPTUNE -> 9
            else -> 1
        }
    val featureId = requiredFeatureForPlanet(planetId)
    val title =
        when (planetId) {
            PlanetId.MARS -> "Mars Expedition"
            PlanetId.MOON -> "Moon Explorer"
            else -> "Deep Space Telemetry"
        }

    if (featureId != null && !installHostState.installManager.isFeatureInstalled(featureId)) {
        installHostState.pendingDiveTarget = planetId to targetPage
        installHostState.pendingSnapCoords = PlanetSnapCoords(planetId, pitch, yaw)
        installHostState.promptInstall(featureId, title) {}
    } else {
        actions.scope.launch {
            when (planetId) {
                PlanetId.MOON -> moonCamera.snapTo(pitch, yaw, moonCamera.zoom)
                PlanetId.MARS -> marsCamera.snapTo(pitch, yaw, marsCamera.zoom)
                else -> camera.snapTo(pitch, yaw, camera.zoom)
            }
        }
        actions.selectPage(targetPage)
    }
}

@Composable
private fun RenderGenericPlanetPage(
    page: Int,
    camera: GlobeState,
    currentTimeMillis: Long,
    showTimeMachine: Boolean,
    showControlsGuide: Boolean,
    actions: ExplorerActions,
) {
    val planetId =
        when (page) {
            4 -> PlanetId.MERCURY
            5 -> PlanetId.VENUS
            6 -> PlanetId.JUPITER
            7 -> PlanetId.SATURN
            8 -> PlanetId.URANUS
            else -> PlanetId.NEPTUNE
        }
    GenericPlanetView(
        planetId = planetId,
        state = camera,
        onBackToSolarSystem = { actions.selectPage(0) },
        sunPosition = AstronomyMath.calculatePlanetSunPosition(planetId, currentTimeMillis),
        epochMillis = currentTimeMillis,
        showTimeMachine = showTimeMachine,
        onToggleTimeMachine = { actions.toggleTimeMachine() },
        showControlsCard = showControlsGuide,
        onToggleControlsCard = actions::toggleControlsGuide,
        onOpenSettings = { actions.setOverlay(ExplorerOverlay.SETTINGS) },
    )
}
