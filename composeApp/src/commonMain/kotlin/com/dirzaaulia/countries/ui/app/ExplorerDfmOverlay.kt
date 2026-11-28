package com.dirzaaulia.countries.ui.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dirzaaulia.countries.core.dynamicapi.FeatureInstallManager
import com.dirzaaulia.countries.core.dynamicapi.FeatureInstallState
import com.dirzaaulia.countries.core.dynamicapi.FeatureInstallStatus
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.ui.components.DynamicMissionConsentDialog
import com.dirzaaulia.countries.ui.components.DynamicMissionDownloadCard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

data class PlanetSnapCoords(
    val planetId: PlanetId,
    val pitch: Float,
    val yaw: Float,
)

class DynamicInstallHostState(
    val installManager: FeatureInstallManager,
    val scope: CoroutineScope,
) {
    var pendingFeatureId by mutableStateOf<String?>(null)
    var pendingMissionTitle by mutableStateOf("Feature Module")
    var pendingOnSuccessAction by mutableStateOf<(() -> Unit)?>(null)
    var showConsentDialog by mutableStateOf(false)
    var pendingSnapCoords by mutableStateOf<PlanetSnapCoords?>(null)
    var pendingDiveTarget by mutableStateOf<Pair<PlanetId, Int>?>(null)

    fun promptInstall(
        featureId: String,
        title: String,
        onSuccess: () -> Unit,
    ) {
        pendingFeatureId = featureId
        pendingMissionTitle = title
        pendingOnSuccessAction = onSuccess
        showConsentDialog = true
    }

    fun confirmDownload(
        onSnapCamera: ((PlanetSnapCoords) -> Unit)? = null,
        onSelectPage: ((Int) -> Unit)? = null,
    ) {
        showConsentDialog = false
        val fid = pendingFeatureId ?: return
        val onSuccess = pendingOnSuccessAction
        val coords = pendingSnapCoords
        val dive = pendingDiveTarget

        scope.launch {
            val success = installManager.requestFeatureInstall(fid)
            if (success) {
                coords?.let { onSnapCamera?.invoke(it) }
                dive?.let { onSelectPage?.invoke(it.second) }
                onSuccess?.invoke()
                reset()
            }
        }
    }

    fun dismiss() {
        reset()
    }

    fun retryDownload(
        onSnapCamera: ((PlanetSnapCoords) -> Unit)? = null,
        onSelectPage: ((Int) -> Unit)? = null,
    ) {
        val fid = pendingFeatureId ?: return
        val onSuccess = pendingOnSuccessAction
        val coords = pendingSnapCoords
        val dive = pendingDiveTarget

        scope.launch {
            val success = installManager.requestFeatureInstall(fid)
            if (success) {
                coords?.let { onSnapCamera?.invoke(it) }
                dive?.let { onSelectPage?.invoke(it.second) }
                onSuccess?.invoke()
                reset()
            }
        }
    }

    private fun reset() {
        showConsentDialog = false
        pendingFeatureId = null
        pendingMissionTitle = "Feature Module"
        pendingOnSuccessAction = null
        pendingSnapCoords = null
        pendingDiveTarget = null
    }
}

@Composable
fun ExplorerDfmOverlay(
    state: DynamicInstallHostState,
    onSnapCamera: ((PlanetSnapCoords) -> Unit)? = null,
    onSelectPage: ((Int) -> Unit)? = null,
) {
    val installStates by state.installManager.installState.collectAsState()

    if (state.showConsentDialog && state.pendingFeatureId != null) {
        DynamicMissionConsentDialog(
            missionTitle = state.pendingMissionTitle,
            onConfirmDownload = { state.confirmDownload(onSnapCamera, onSelectPage) },
            onDismiss = state::dismiss,
        )
    } else if (state.pendingFeatureId != null) {
        val fid = state.pendingFeatureId.toString()
        val featureState =
            installStates[fid] ?: FeatureInstallState(
                featureId = fid,
                status = FeatureInstallStatus.DOWNLOADING,
            )
        DynamicMissionDownloadCard(
            missionTitle = state.pendingMissionTitle.uppercase(),
            installState = featureState,
            onRetry = { state.retryDownload(onSnapCamera, onSelectPage) },
            onClose = state::dismiss,
        )
    }
}
