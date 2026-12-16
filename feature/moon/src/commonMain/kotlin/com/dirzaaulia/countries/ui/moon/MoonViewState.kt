package com.dirzaaulia.countries.ui.moon

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.dirzaaulia.countries.domain.astronomy.AstronomyMath
import com.dirzaaulia.countries.domain.astronomy.MoonInfo
import com.dirzaaulia.countries.domain.moon.LunarLandmark
import com.dirzaaulia.countries.domain.moon.LunarLandmarkType
import com.dirzaaulia.countries.platform.currentEpochMillis
import kotlinx.coroutines.delay

internal class MoonViewState(
    selectedDayOfYear: Int,
) {
    var selectedCategory by mutableStateOf<LunarLandmarkType?>(null)
    var selectedLandmark by mutableStateOf<LunarLandmark?>(null)
    var selectedDayOfYear by mutableStateOf(selectedDayOfYear)
    var showMoonDetailSheet by mutableStateOf(false)
    var currentYear = 0
    var todayDayOfYear = 0
    var totalDaysInYear = 0
    lateinit var displayedMoonInfo: MoonInfo
    var starTwinkle = 0f
}

@Composable
internal fun rememberMoonViewState(moonInfo: MoonInfo): MoonViewState {
    var now by remember { mutableStateOf(currentEpochMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3_600_000L)
            now = currentEpochMillis()
        }
    }
    val (year, today, _) = remember(now) { epochMillisToYearAndDay(now) }
    val viewState = remember { MoonViewState(today) }
    val totalDays = if (isLeapYear(year)) 366 else 365
    LaunchedEffect(year, today) {
        viewState.selectedDayOfYear = viewState.selectedDayOfYear.coerceIn(1, totalDays)
    }
    val selectedDay = viewState.selectedDayOfYear.coerceIn(1, totalDays)
    val displayed =
        remember(selectedDay, year, today, moonInfo) {
            if (selectedDay == today) {
                moonInfo
            } else {
                AstronomyMath.calculateMoonInfo(dayOfYearToEpochMillis(year, selectedDay))
            }
        }
    val transition = rememberInfiniteTransition(label = "moonStarTwinkle")
    val twinkle by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "moonStarTwinkle",
    )
    viewState.currentYear = year
    viewState.todayDayOfYear = today
    viewState.totalDaysInYear = totalDays
    viewState.displayedMoonInfo = displayed
    viewState.starTwinkle = twinkle
    return viewState
}

@Composable
internal fun MoonSheets(
    selectedLandmark: LunarLandmark?,
    onCloseLandmarkSheet: () -> Unit,
    showMoonDetailSheet: Boolean,
    displayedMoonInfo: MoonInfo,
    onCloseDetailSheet: () -> Unit,
    onFlyToSite: (Double, Double) -> Unit,
) {
    selectedLandmark?.let { landmark ->
        LunarLandmarkSheet(
            landmark = landmark,
            onClose = onCloseLandmarkSheet,
            onFlyToSite = onFlyToSite,
        )
    }

    if (showMoonDetailSheet) {
        MoonDetailSheet(
            moonInfo = displayedMoonInfo,
            onClose = onCloseDetailSheet,
        )
    }
}
