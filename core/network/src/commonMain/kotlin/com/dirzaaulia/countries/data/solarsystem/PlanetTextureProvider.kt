package com.dirzaaulia.countries.data.solarsystem

import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.platform.platformHttpClientEngine
import com.dirzaaulia.countries.platform.readCachedPlanetTexture
import com.dirzaaulia.countries.platform.writeCachedPlanetTexture
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.concurrent.Volatile

/**
 * Universal CDN Texture Provider for 3D Planetary Visualization.
 * Fetches renderer-ready NASA Eyes maps from the versioned Oracle CDN release,
 * backed by a thread-safe in-memory cache and platform disk cache for offline startup.
 */
object PlanetTextureProvider {
    private val cacheMutex = Mutex()
    private val memoryCache = mutableMapOf<PlanetId, ByteArray>()

    @Volatile
    private var memorySnapshot: Map<PlanetId, ByteArray> = emptyMap()

    @Volatile
    private var cachedNightTexture: ByteArray? = null

    @Volatile
    private var cachedCloudTexture: ByteArray? = null

    private val httpClient by lazy {
        HttpClient(platformHttpClientEngine()) {
            expectSuccess = true
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000
                requestTimeoutMillis = 30_000
                socketTimeoutMillis = 20_000
            }
        }
    }

    private val cdnMirrors =
        arrayOf(
            "https://files.dirzaaulia.com/countries/textures/eyes-v1/",
            "https://files.168.110.196.30.sslip.io/countries/textures/eyes-v1/",
        )

    suspend fun getOrFetchTexture(planetId: PlanetId): ByteArray? =
        withContext(Dispatchers.Default) {
            cacheMutex.withLock { memoryCache[planetId] }?.let { return@withContext it }

            val filename = resolveTextureFilename(planetId)
            readCachedPlanetTexture(filename)?.takeIf(::isValidImageBytes)?.let { diskBytes ->
                cacheMutex.withLock {
                    memoryCache[planetId] = diskBytes
                    memorySnapshot = memoryCache.toMap()
                }
                return@withContext diskBytes
            }

            val bytes = fetchFromCdn(filename)
            if (bytes != null && isValidImageBytes(bytes)) {
                writeCachedPlanetTexture(filename, bytes)
                cacheMutex.withLock {
                    memoryCache[planetId] = bytes
                    memorySnapshot = memoryCache.toMap()
                }
            }
            bytes
        }

    suspend fun getOrFetchEarthNightTexture(): ByteArray? =
        withContext(Dispatchers.Default) {
            cachedNightTexture?.let { return@withContext it }
            val filename = "earth_night.jpg"
            readCachedPlanetTexture(filename)?.takeIf(::isValidImageBytes)?.let { diskBytes ->
                cacheMutex.withLock { cachedNightTexture = diskBytes }
                return@withContext diskBytes
            }

            val bytes = fetchFromCdn(filename)
            if (bytes != null && isValidImageBytes(bytes)) {
                writeCachedPlanetTexture(filename, bytes)
                cacheMutex.withLock { cachedNightTexture = bytes }
            }
            bytes
        }

    suspend fun getOrFetchEarthCloudTexture(): ByteArray? =
        withContext(Dispatchers.Default) {
            cachedCloudTexture?.let { return@withContext it }
            val filename = "earth_clouds.jpg"
            readCachedPlanetTexture(filename)?.takeIf(::isValidImageBytes)?.let { diskBytes ->
                cacheMutex.withLock { cachedCloudTexture = diskBytes }
                return@withContext diskBytes
            }

            val bytes = fetchFromCdn(filename)
            if (bytes != null && isValidImageBytes(bytes)) {
                writeCachedPlanetTexture(filename, bytes)
                cacheMutex.withLock { cachedCloudTexture = bytes }
            }
            bytes
        }

    fun getCachedTexture(planetId: PlanetId): ByteArray? = memorySnapshot[planetId]

    fun clearCache() {
        memorySnapshot = emptyMap()
        cachedNightTexture = null
        cachedCloudTexture = null
        memoryCache.clear()
    }

    private fun resolveTextureFilename(planetId: PlanetId): String =
        when (planetId) {
            PlanetId.EARTH -> "earth_day.jpg"
            PlanetId.MOON -> "moon.jpg"
            PlanetId.MARS -> "mars.jpg"
            PlanetId.MERCURY -> "mercury.jpg"
            PlanetId.VENUS -> "venus.jpg"
            PlanetId.JUPITER -> "jupiter.jpg"
            PlanetId.SATURN -> "saturn.jpg"
            PlanetId.URANUS -> "uranus.jpg"
            PlanetId.NEPTUNE -> "neptune.jpg"
            PlanetId.SUN -> "sun.jpg"
        }

    private fun isValidImageBytes(bytes: ByteArray): Boolean {
        if (bytes.size < 1024) return false
        val isJpeg = bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()
        val isPng =
            bytes.size >= 4 &&
                bytes[0] == 0x89.toByte() &&
                bytes[1] == 0x50.toByte() &&
                bytes[2] == 0x4E.toByte() &&
                bytes[3] == 0x47.toByte()
        return isJpeg || isPng
    }

    private suspend fun fetchFromCdn(filename: String): ByteArray? {
        for (baseUrl in cdnMirrors) {
            try {
                val bytes = httpClient.get("$baseUrl$filename").body<ByteArray>()
                if (isValidImageBytes(bytes)) return bytes
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                // Both mirrors serve the same converted release; never substitute a globe portrait.
            }
        }
        return null
    }
}
