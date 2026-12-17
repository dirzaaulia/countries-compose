package com.dirzaaulia.countries.ui.app

import com.dirzaaulia.countries.platform.currentEpochMillis

internal fun ExplorerActions.scrubStarted() = update { it.copy(isTimeMachineLive = false, isSimulationPlaying = false) }

internal fun ExplorerActions.selectEpoch(epoch: Long) {
    update { it.copy(currentTimeMillis = epoch, isTimeMachineLive = false) }
    economyVm.updateTime(epoch)
}

internal fun ExplorerActions.resetLive() {
    val now = currentEpochMillis()
    update { it.copy(currentTimeMillis = now, isTimeMachineLive = true, isSimulationPlaying = false) }
    economyVm.updateTime(now)
}

internal fun ExplorerActions.toggleSimulationPlayPause() = update { it.copy(isSimulationPlaying = !it.isSimulationPlaying, isTimeMachineLive = false) }

internal fun ExplorerActions.toggleSimulationDirection() = update { it.copy(isReversePlayback = !it.isReversePlayback) }

internal fun ExplorerActions.setSimulationSpeedMultiplier(mult: Float) = update { it.copy(timeMultiplier = mult) }
