package com.dirzaaulia.countries.wallpaper

import android.content.Context
import com.dirzaaulia.countries.data.openmeteo.OpenMeteoApiClient
import com.dirzaaulia.countries.data.solarsystem.PlanetTextureProvider
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import com.dirzaaulia.countries.platform.platformHttpClientEngine
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

internal data class LoadedPlanetTextures(
    val planetId: PlanetId,
    val dayBytes: ByteArray,
    val nightBytes: ByteArray? = null,
    val cloudBytes: ByteArray? = null,
)

internal object TerraWallpaperWeatherSync {
    const val WEATHER_TTL_MS = 10L * 60L * 1000L

    private val json by lazy {
        Json { ignoreUnknownKeys = true }
    }

    private val httpClient by lazy {
        HttpClient(platformHttpClientEngine()) {
            install(HttpTimeout) {
                connectTimeoutMillis = 12_000
                requestTimeoutMillis = 18_000
                socketTimeoutMillis = 12_000
            }
        }
    }

    private val weatherClient by lazy {
        OpenMeteoApiClient(client = httpClient, json = json)
    }

    suspend fun loadTextures(planetId: PlanetId): LoadedPlanetTextures? =
        withContext(Dispatchers.IO) {
            if (planetId == PlanetId.EARTH) {
                coroutineScope {
                    val dayDef = async { PlanetTextureProvider.getOrFetchTexture(PlanetId.EARTH) }
                    val nightDef = async { PlanetTextureProvider.getOrFetchEarthNightTexture() }
                    val cloudDef = async { PlanetTextureProvider.getOrFetchEarthCloudTexture() }
                    val day = dayDef.await() ?: return@coroutineScope null
                    LoadedPlanetTextures(
                        planetId = PlanetId.EARTH,
                        dayBytes = day,
                        nightBytes = nightDef.await(),
                        cloudBytes = cloudDef.await(),
                    )
                }
            } else {
                val day = PlanetTextureProvider.getOrFetchTexture(planetId) ?: return@withContext null
                LoadedPlanetTextures(
                    planetId = planetId,
                    dayBytes = day,
                )
            }
        }

    suspend fun refreshWeatherIfStale(
        context: Context,
        config: TerraWallpaperConfig,
        force: Boolean = false,
    ): Boolean =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            if (!force && now - config.lastWeatherFetchMillis < WEATHER_TTL_MS && config.lastWeatherFetchMillis > 0L) {
                return@withContext false
            }
            try {
                val weather = weatherClient.fetchWeatherData(config.city.lat, config.city.lng) ?: return@withContext false
                TerraWallpaperPrefs.saveWeatherCache(
                    context = context,
                    weatherCode = weather.code,
                    tempC = weather.tempC,
                    humidity = weather.humidity,
                    windSpeedKmh = weather.windSpeed,
                    fetchedAtMillis = now,
                )
                true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
        }
}
