package com.dirzaaulia.countries.platform

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent

actual val isLiveWallpaperSupported: Boolean = true

actual fun openLiveWallpaperPicker() {
    val ctx = platformApplicationContext ?: return
    val component =
        ComponentName(
            ctx.packageName,
            "com.dirzaaulia.countries.wallpaper.TerraLiveWallpaperService",
        )
    val intent =
        Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    try {
        ctx.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        try {
            val fallback =
                Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            ctx.startActivity(fallback)
        } catch (_: ActivityNotFoundException) {
            // Device does not expose a live wallpaper chooser.
        }
    }
}

actual fun openLiveWallpaperSettings() {
    val ctx = platformApplicationContext ?: return
    val intent =
        Intent().apply {
            component =
                ComponentName(
                    ctx.packageName,
                    "com.dirzaaulia.countries.wallpaper.TerraWallpaperSettingsActivity",
                )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    try {
        ctx.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        openLiveWallpaperPicker()
    }
}
