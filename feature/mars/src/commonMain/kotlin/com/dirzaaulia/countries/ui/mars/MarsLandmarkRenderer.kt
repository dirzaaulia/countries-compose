package com.dirzaaulia.countries.ui.mars

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.dirzaaulia.countries.domain.globe.GlobeState
import com.dirzaaulia.countries.domain.globe.latLngToCartesian
import com.dirzaaulia.countries.domain.globe.rotateX
import com.dirzaaulia.countries.domain.globe.rotateY
import com.dirzaaulia.countries.domain.globe.toRadians
import com.dirzaaulia.countries.domain.mars.MarsLandmark
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawMarsLandmarkBeacon(
    landmark: MarsLandmark,
    state: GlobeState,
    radius: Float,
    canvasCenter: Offset,
    starTwinkle: Float,
    isSelected: Boolean,
    roboticColor: Color,
    geologicalColor: Color,
    polarColor: Color,
    defaultColor: Color,
) {
    val effectiveRotX = state.rotationX.toDouble()
    val effectiveRotY = state.rotationY.toDouble()
    val cosX = cos(effectiveRotX.toRadians)
    val sinX = sin(effectiveRotX.toRadians)
    val cosY = cos(effectiveRotY.toRadians)
    val sinY = sin(effectiveRotY.toRadians)

    var p = latLngToCartesian(landmark.lat, landmark.lng, radius.toDouble())
    p = rotateY(p, cosY, sinY)
    p = rotateX(p, cosX, sinX)

    if (p.z > 0.0) {
        val ax = canvasCenter.x + p.x.toFloat()
        val ay = canvasCenter.y - p.y.toFloat()
        val center = Offset(ax, ay)

        val color =
            when (landmark.category) {
                "ROVER", "LANDER" -> roboticColor
                "MOUNTAIN", "CANYON", "BASIN" -> geologicalColor
                "POLAR_CAP" -> polarColor
                else -> defaultColor
            }

        val isFeature = landmark.category != "ROVER" && landmark.category != "LANDER"

        if (!isFeature) {
            drawCircle(
                color = color.copy(alpha = if (isSelected) 0.45f * starTwinkle else 0.25f),
                radius = if (isSelected) 26f else 16f,
                center = center,
            )
        }

        drawCircle(
            color = color.copy(alpha = if (isSelected) 0.9f else 0.65f),
            radius =
                if (isSelected) {
                    16f
                } else if (isFeature) {
                    9f
                } else {
                    11f
                },
            center = center,
            style = Stroke(width = if (isSelected) 2.5f else 1.8f),
        )

        if (!isFeature) {
            drawCircle(
                color = color,
                radius = if (isSelected) 8f else 5.5f,
                center = center,
                style = Fill,
            )
        }

        drawCircle(
            color = Color.White.copy(alpha = if (isFeature) 0.5f else 1.0f),
            radius = if (isSelected) 4f else 2.5f,
            center = center,
            style = Fill,
        )
    }
}
