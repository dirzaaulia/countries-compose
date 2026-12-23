package com.dirzaaulia.countries.wallpaper

import com.dirzaaulia.countries.platform.platformHttpClientEngine
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal object TerraWallpaperGeocodingClient {
    private val httpClient by lazy {
        HttpClient(platformHttpClientEngine()) {
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 12_000
                socketTimeoutMillis = 10_000
            }
        }
    }

    suspend fun searchCities(query: String): List<WallpaperCity> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@withContext emptyList()
            try {
                val raw =
                    httpClient
                        .get("https://geocoding-api.open-meteo.com/v1/search") {
                            parameter("name", trimmed)
                            parameter("count", 8)
                            parameter("language", "en")
                            parameter("format", "json")
                        }.bodyAsText()
                parseResults(raw)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        }

    private fun parseResults(raw: String): List<WallpaperCity> {
        val results = JSONObject(raw).optJSONArray("results") ?: return emptyList()
        return buildList {
            for (i in 0 until results.length()) {
                val item = results.optJSONObject(i) ?: continue
                val name = item.optString("name").takeIf { it.isNotBlank() } ?: continue
                val lat = item.optDouble("latitude", Double.NaN)
                val lng = item.optDouble("longitude", Double.NaN)
                if (lat.isNaN() || lng.isNaN()) continue
                val admin1 = item.optString("admin1")
                val country = item.optString("country")
                val region = listOf(admin1, country).filter { it.isNotBlank() }.joinToString(", ")
                val tz = item.optString("timezone")
                val geoId = item.optLong("id", 0L)
                val id = if (geoId > 0L) "geo_$geoId" else "${name.lowercase()}_${lat.toInt()}_${lng.toInt()}"
                add(
                    WallpaperCity(
                        id = id,
                        label = name,
                        region = region,
                        lat = lat,
                        lng = lng,
                        timezoneId = tz,
                        fallbackOffsetMinutes = 0,
                    ),
                )
            }
        }
    }
}
