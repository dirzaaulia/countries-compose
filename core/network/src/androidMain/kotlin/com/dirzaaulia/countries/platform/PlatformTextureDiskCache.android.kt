package com.dirzaaulia.countries.platform

import java.io.File

private const val TEXTURE_CACHE_DIR = "planet_textures/eyes-v1"

private fun resolveCacheFile(filename: String): File? {
    val ctx = platformApplicationContext ?: return null
    val safeName = filename.substringAfterLast('/').substringAfterLast('\\')
    if (safeName.isBlank()) return null
    return File(File(ctx.cacheDir, TEXTURE_CACHE_DIR), safeName)
}

actual fun readCachedPlanetTexture(filename: String): ByteArray? =
    try {
        val file = resolveCacheFile(filename) ?: return null
        if (file.isFile && file.length() >= 1024L) file.readBytes() else null
    } catch (_: Exception) {
        null
    }

actual fun writeCachedPlanetTexture(
    filename: String,
    bytes: ByteArray,
) {
    try {
        val target = resolveCacheFile(filename) ?: return
        target.parentFile?.mkdirs()
        val tempFile = File(target.parentFile, "${target.name}.tmp")
        tempFile.writeBytes(bytes)
        if (!tempFile.renameTo(target)) {
            target.writeBytes(bytes)
            tempFile.delete()
        }
    } catch (_: Exception) {
        // Non-fatal: disk cache is best-effort for offline startup & live wallpaper.
    }
}
