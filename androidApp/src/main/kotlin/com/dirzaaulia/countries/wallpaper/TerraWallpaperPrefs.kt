package com.dirzaaulia.countries.wallpaper

import android.content.Context
import android.content.SharedPreferences
import com.dirzaaulia.countries.BuildConfig
import com.dirzaaulia.countries.domain.solarsystem.PlanetId
import org.json.JSONArray
import org.json.JSONObject
import java.util.TimeZone

enum class WallpaperMode {
    CELESTIAL,
    ATMOSPHERE,
}

data class WallpaperCity(
    val id: String,
    val label: String,
    val region: String,
    val lat: Double,
    val lng: Double,
    val timezoneId: String,
    val fallbackOffsetMinutes: Int = 0,
)

data class TerraWallpaperConfig(
    val mode: WallpaperMode = WallpaperMode.CELESTIAL,
    val planetId: PlanetId = PlanetId.EARTH,
    val city: WallpaperCity = TerraWallpaperPrefs.DEFAULT_CITY,
    val gyroParallaxEnabled: Boolean = true,
    val autoRotateEnabled: Boolean = true,
    val weatherCode: Int = 0,
    val tempC: Double = 28.0,
    val humidity: Int = 72,
    val windSpeedKmh: Double = 10.0,
    val showDecimalTemp: Boolean = false,
    val lastWeatherFetchMillis: Long = 0L,
    val isDemoActive: Boolean = false,
    val demoWeatherCode: Int? = null,
    val demoHourFloat: Float? = null,
) {
    val effectiveWeatherCode: Int
        get() =
            if (TerraWallpaperPrefs.isDevLabEnabled && isDemoActive && demoWeatherCode != null) {
                demoWeatherCode
            } else {
                weatherCode
            }

    val effectiveHourOverride: Float?
        get() =
            if (TerraWallpaperPrefs.isDevLabEnabled && isDemoActive) {
                demoHourFloat
            } else {
                null
            }
}

object TerraWallpaperPrefs {
    const val PREFS_NAME = "terra_live_wallpaper_prefs"
    const val MAX_RECENT_CITIES = 5
    const val KEY_CITY_JSON = "selected_city_json"
    const val KEY_WEATHER_CODE = "cached_weather_code"
    const val KEY_TEMP_C = "cached_temp_c"
    const val KEY_HUMIDITY = "cached_humidity"
    const val KEY_WIND_KMH = "cached_wind_kmh"
    const val KEY_LAST_FETCH = "last_weather_fetch_ms"

    private const val KEY_MODE = "wallpaper_mode"
    private const val KEY_PLANET = "selected_planet"
    private const val KEY_LEGACY_CITY = "selected_city"
    private const val KEY_RECENT_CITIES_JSON = "recent_cities_json"
    private const val KEY_GYRO = "gyro_parallax_enabled"
    private const val KEY_AUTO_ROTATE = "auto_rotate_enabled"
    private const val KEY_DECIMAL_TEMP = "show_decimal_temp"
    private const val KEY_DEMO_ACTIVE = "dev_demo_active"
    private const val KEY_DEMO_WEATHER = "dev_demo_weather_code"
    private const val KEY_DEMO_HOUR = "dev_demo_hour_float"

    val isDevLabEnabled: Boolean
        get() = BuildConfig.DEBUG || BuildConfig.IS_NON_PROD

    val DEFAULT_CITY = WallpaperCity("jakarta", "Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta", 420)

    private val LEGACY_CITY_MAP =
        mapOf(
            "jakarta" to DEFAULT_CITY,
            "tokyo" to WallpaperCity("tokyo", "Tokyo", "Japan", 35.6762, 139.6503, "Asia/Tokyo", 540),
            "london" to WallpaperCity("london", "London", "United Kingdom", 51.5074, -0.1278, "Europe/London", 0),
            "new_york" to WallpaperCity("new_york", "New York", "United States", 40.7128, -74.0060, "America/New_York", -300),
            "reykjavik" to WallpaperCity("reykjavik", "Reykjavik", "Iceland", 64.1466, -21.9426, "Atlantic/Reykjavik", 0),
            "sydney" to WallpaperCity("sydney", "Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney", 600),
        )

    val SUPPORTED_PLANETS: List<PlanetId> = listOf(PlanetId.EARTH, PlanetId.MOON, PlanetId.MARS, PlanetId.SATURN)

    fun prefs(context: Context): SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun resolveUtcOffsetMinutes(city: WallpaperCity): Int {
        if (city.timezoneId.isBlank()) return city.fallbackOffsetMinutes
        val tz = TimeZone.getTimeZone(city.timezoneId)
        return if (tz.id == "GMT" && !city.timezoneId.equals("GMT", ignoreCase = true) && !city.timezoneId.equals("UTC", ignoreCase = true)) {
            city.fallbackOffsetMinutes
        } else {
            tz.getOffset(System.currentTimeMillis()) / 60_000
        }
    }

    fun load(context: Context): TerraWallpaperConfig {
        val sp = prefs(context)
        val mode = WallpaperMode.entries.firstOrNull { it.name == sp.getString(KEY_MODE, WallpaperMode.CELESTIAL.name) } ?: WallpaperMode.CELESTIAL
        val planet = SUPPORTED_PLANETS.firstOrNull { it.name == sp.getString(KEY_PLANET, PlanetId.EARTH.name) } ?: PlanetId.EARTH
        val city = loadSelectedCity(sp)
        val demoActive = isDevLabEnabled && sp.getBoolean(KEY_DEMO_ACTIVE, false)
        val demoWeather = if (sp.contains(KEY_DEMO_WEATHER)) sp.getInt(KEY_DEMO_WEATHER, 0) else null
        val demoHour = if (sp.contains(KEY_DEMO_HOUR)) sp.getFloat(KEY_DEMO_HOUR, 12f) else null
        return TerraWallpaperConfig(
            mode = mode,
            planetId = planet,
            city = city,
            gyroParallaxEnabled = sp.getBoolean(KEY_GYRO, true),
            autoRotateEnabled = sp.getBoolean(KEY_AUTO_ROTATE, true),
            weatherCode = sp.getInt(KEY_WEATHER_CODE, 0),
            tempC = sp.getFloat(KEY_TEMP_C, 28f).toDouble(),
            humidity = sp.getInt(KEY_HUMIDITY, 72),
            windSpeedKmh = sp.getFloat(KEY_WIND_KMH, 10f).toDouble(),
            showDecimalTemp = sp.getBoolean(KEY_DECIMAL_TEMP, false),
            lastWeatherFetchMillis = sp.getLong(KEY_LAST_FETCH, 0L),
            isDemoActive = demoActive,
            demoWeatherCode = if (demoActive) demoWeather else null,
            demoHourFloat = if (demoActive) demoHour else null,
        )
    }

    fun loadRecentCities(context: Context): List<WallpaperCity> {
        val raw = prefs(context).getString(KEY_RECENT_CITIES_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    parseCity(arr.optJSONObject(i))?.let(::add)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun setMode(
        context: Context,
        mode: WallpaperMode,
    ) = prefs(context).edit().putString(KEY_MODE, mode.name).apply()

    fun setPlanet(
        context: Context,
        planetId: PlanetId,
    ) = prefs(context).edit().putString(KEY_PLANET, planetId.name).apply()

    fun selectCity(
        context: Context,
        city: WallpaperCity,
    ) {
        val updatedRecent =
            (listOf(city) + loadRecentCities(context).filterNot { it.id == city.id })
                .take(MAX_RECENT_CITIES)
        val arr = JSONArray().apply { updatedRecent.forEach { put(cityToJson(it)) } }
        prefs(context)
            .edit()
            .putString(KEY_CITY_JSON, cityToJson(city).toString())
            .putString(KEY_RECENT_CITIES_JSON, arr.toString())
            .putLong(KEY_LAST_FETCH, 0L)
            .putBoolean(KEY_DEMO_ACTIVE, false)
            .apply()
    }

    fun setGyroParallax(
        context: Context,
        enabled: Boolean,
    ) = prefs(context).edit().putBoolean(KEY_GYRO, enabled).apply()

    fun setAutoRotate(
        context: Context,
        enabled: Boolean,
    ) = prefs(context).edit().putBoolean(KEY_AUTO_ROTATE, enabled).apply()

    fun setShowDecimalTemp(
        context: Context,
        enabled: Boolean,
    ) = prefs(context).edit().putBoolean(KEY_DECIMAL_TEMP, enabled).apply()

    fun setDemoOverride(
        context: Context,
        weatherCode: Int,
        hourFloat: Float,
    ) {
        if (!isDevLabEnabled) return
        prefs(context)
            .edit()
            .putString(KEY_MODE, WallpaperMode.ATMOSPHERE.name)
            .putBoolean(KEY_DEMO_ACTIVE, true)
            .putInt(KEY_DEMO_WEATHER, weatherCode)
            .putFloat(KEY_DEMO_HOUR, hourFloat.coerceIn(0f, 23.98f))
            .apply()
    }

    fun clearDemoOverride(context: Context) {
        prefs(context)
            .edit()
            .putBoolean(KEY_DEMO_ACTIVE, false)
            .remove(KEY_DEMO_WEATHER)
            .remove(KEY_DEMO_HOUR)
            .putLong(KEY_LAST_FETCH, 0L)
            .apply()
    }

    fun saveWeatherCache(
        context: Context,
        weatherCode: Int,
        tempC: Double,
        humidity: Int,
        windSpeedKmh: Double,
        fetchedAtMillis: Long,
    ) {
        prefs(context)
            .edit()
            .putInt(KEY_WEATHER_CODE, weatherCode)
            .putFloat(KEY_TEMP_C, tempC.toFloat())
            .putInt(KEY_HUMIDITY, humidity)
            .putFloat(KEY_WIND_KMH, windSpeedKmh.toFloat())
            .putLong(KEY_LAST_FETCH, fetchedAtMillis)
            .apply()
    }

    private fun loadSelectedCity(sp: SharedPreferences): WallpaperCity {
        val raw = sp.getString(KEY_CITY_JSON, null)
        if (!raw.isNullOrBlank()) {
            runCatching { parseCity(JSONObject(raw)) }.getOrNull()?.let { return it }
        }
        val legacyId = sp.getString(KEY_LEGACY_CITY, null)
        return LEGACY_CITY_MAP[legacyId] ?: DEFAULT_CITY
    }

    private fun cityToJson(city: WallpaperCity): JSONObject =
        JSONObject()
            .put("id", city.id)
            .put("label", city.label)
            .put("region", city.region)
            .put("lat", city.lat)
            .put("lng", city.lng)
            .put("tz", city.timezoneId)
            .put("off", city.fallbackOffsetMinutes)

    private fun parseCity(obj: JSONObject?): WallpaperCity? {
        obj ?: return null
        val label = obj.optString("label").takeIf { it.isNotBlank() } ?: return null
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: label.lowercase()
        return WallpaperCity(
            id = id,
            label = label,
            region = obj.optString("region"),
            lat = obj.optDouble("lat", DEFAULT_CITY.lat),
            lng = obj.optDouble("lng", DEFAULT_CITY.lng),
            timezoneId = obj.optString("tz"),
            fallbackOffsetMinutes = obj.optInt("off", 0),
        )
    }
}
