package com.dirzaaulia.countries.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.platform.openLiveWallpaperPicker
import com.dirzaaulia.countries.platform.openLiveWallpaperSettings
import com.dirzaaulia.countries.ui.theme.Spacing

@Composable
internal fun LiveWallpaperSettingsCard(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(Spacing.md),
        color = Color(0x260EA5E9),
        border = BorderStroke(1.dp, Color(0x5538BDF8)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Wallpaper,
                    contentDescription = "3D Live Wallpaper",
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "3D LIVE WALLPAPER",
                    color = Color(0xFF38BDF8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
            Text(
                text = "Choose Celestial 3D (pure space super wallpaper with Earth, Moon, Mars, or Saturn) or Atmospheric Widget (live weather glass refraction & editorial typography).",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                OutlinedButton(
                    onClick = ::openLiveWallpaperSettings,
                    shape = RoundedCornerShape(Spacing.sm),
                    border = BorderStroke(1.dp, Color(0x6638BDF8)),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "CUSTOMIZE",
                        color = Color(0xFF7DD3FC),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Button(
                    onClick = ::openLiveWallpaperPicker,
                    shape = RoundedCornerShape(Spacing.sm),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "SET WALLPAPER",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
