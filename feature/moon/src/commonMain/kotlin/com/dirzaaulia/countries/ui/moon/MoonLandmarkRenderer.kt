package com.dirzaaulia.countries.ui.moon

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.dirzaaulia.countries.domain.moon.LunarLandmarkType

internal fun DrawScope.drawLunarLandmarkBeacon(
    center: Offset,
    isSelected: Boolean,
    starTwinkle: Float,
    type: LunarLandmarkType,
) {
    val beaconColor =
        when (type) {
            LunarLandmarkType.CREWED_APOLLO -> Color(0xFFF59E0B)
            LunarLandmarkType.HISTORIC_ROBOTIC -> Color(0xFFF43F5E)
            LunarLandmarkType.MODERN_INTERNATIONAL -> Color(0xFF06B6D4)
            LunarLandmarkType.COMMERCIAL_CLPS -> Color(0xFF10B981)
            LunarLandmarkType.LUNAR_MARE -> Color(0xFFC084FC)
            LunarLandmarkType.IMPACT_CRATER -> Color(0xFF94A3B8)
            LunarLandmarkType.ARTEMIS_SOUTH_POLE -> Color(0xFF8B5CF6)
        }

    val isGeology = type == LunarLandmarkType.LUNAR_MARE || type == LunarLandmarkType.IMPACT_CRATER

    if (!isGeology) {
        drawCircle(
            color = beaconColor.copy(alpha = if (isSelected) 0.45f * starTwinkle else 0.25f),
            radius = if (isSelected) 26f else 16f,
            center = center,
        )
    }

    drawCircle(
        color = beaconColor.copy(alpha = if (isSelected) 0.9f else 0.65f),
        radius =
            if (isSelected) {
                16f
            } else if (isGeology) {
                9f
            } else {
                11f
            },
        center = center,
        style = Stroke(width = if (isSelected) 2.5f else 1.8f),
    )

    if (!isGeology) {
        drawCircle(
            color = beaconColor,
            radius = if (isSelected) 8f else 5.5f,
            center = center,
            style = Fill,
        )
    }

    drawCircle(
        color = Color.White.copy(alpha = if (isGeology) 0.5f else 1.0f),
        radius = if (isSelected) 4f else 2.5f,
        center = center,
        style = Fill,
    )
}
