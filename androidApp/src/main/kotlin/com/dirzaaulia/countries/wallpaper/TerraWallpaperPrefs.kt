package com.dirzaaulia.countries.wallpaper

import android.content.Context
import android.content.SharedPreferences
import com.dirzaaulia.countries.domain.solarsystem.PlanetId

enum class WallpaperMode {
    CELESTIAL,
    ATMOSPHERE,
}

data class WallpaperCityPreset(
    val id: String,
    val label: String,
    val lat: Double,
    val lng: Double,
    val utcOffsetMinutes: Int,
)

data class TerraWallpaperConfig(
    val mode: WallpaperMode = WallpaperMode.CELESTIAL,
    val planetId: PlanetId = PlanetId.EARTH,
    val city: WallpaperCityPreset = TerraWallpaperPrefs.CITY_PRESETS.first(),
    val gyroParallaxEnabled: Boolean = true,
    val autoRotateEnabled: Boolean = true,
    val weatherCode: Int = 0,
    val tempC: Double = 28.0,
    val lastWeatherFetchMillis: Long = 0L,
)

object TerraWallpaperPrefs {
    const val PREFS_NAME = "terra_live_wallpaper_prefs"

    private const val KEY_MODE = "wallpaper_mode"
    private const val KEY_PLANET = "selected_planet"
    private const val KEY_CITY = "selected_city"
    private const val KEY_GYRO = "gyro_parallax_enabled"
    private const val KEY_AUTO_ROTATE = "auto_rotate_enabled"
    private const val KEY_WEATHER_CODE = "cached_weather_code"
    private const val KEY_TEMP_C = "cached_temp_c"
    private const val KEY_LAST_FETCH = "last_weather_fetch_ms"

    val SUPPORTED_PLANETS: List<PlanetId> =
        listOf(
            PlanetId.EARTH,
            PlanetId.MOON,
            PlanetId.MARS,
            PlanetId.SATURN,
        )

    val CITY_PRESETS: List<WallpaperCityPreset> =
        listOf(
            WallpaperCityPreset("jakarta", "Jakarta", -6.2088, 106.8456, 420),
            WallpaperCityPreset("tokyo", "Tokyo", 35.6762, 139.6503, 540),
            WallpaperCityPreset("london", "London", 51.5074, -0.1278, 0),
            WallpaperCityPreset("new_york", "New York", 40.7128, -74.0060, -300),
            WallpaperCityPreset("reykjavik", "Reykjavik", 64.1466, -21.9426, 0),
            WallpaperCityPreset("sydney", "Sydney", -33.8688, 151.2093, 600),
        )

    fun prefs(context: Context): SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): TerraWallpaperConfig {
        val sp = prefs(context)
        val modeName = sp.getString(KEY_MODE, WallpaperMode.CELESTIAL.name)
        val mode = WallpaperMode.entries.firstOrNull { it.name == modeName } ?: WallpaperMode.CELESTIAL
        val planetName = sp.getString(KEY_PLANET, PlanetId.EARTH.name)
        val planet = SUPPORTED_PLANETS.firstOrNull { it.name == planetName } ?: PlanetId.EARTH
        val cityId = sp.getString(KEY_CITY, CITY_PRESETS.first().id)
        val city = CITY_PRESETS.firstOrNull { it.id == cityId } ?: CITY_PRESETS.first()
        return TerraWallpaperConfig(
            mode = mode,
            planetId = planet,
            city = city,
            gyroParallaxEnabled = sp.getBoolean(KEY_GYRO, true),
            autoRotateEnabled = sp.getBoolean(KEY_AUTO_ROTATE, true),
            weatherCode = sp.getInt(KEY_WEATHER_CODE, 0),
            tempC = sp.getFloat(KEY_TEMP_C, 28f).toDouble(),
            lastWeatherFetchMillis = sp.getLong(KEY_LAST_FETCH, 0L),
        )
    }

    fun setMode(
        context: Context,
        mode: WallpaperMode,
    ) {
        prefs(context).edit().putString(KEY_MODE, mode.name).apply()
    }

    fun setPlanet(
        context: Context,
        planetId: PlanetId,
    ) {
        prefs(context).edit().putString(KEY_PLANET, planetId.name).apply()
    }

    fun setCity(
        context: Context,
        cityId: String,
    ) {
        prefs(context)
            .edit()
            .putString(KEY_CITY, cityId)
            .putLong(KEY_LAST_FETCH, 0L)
            .apply()
    }

    fun setGyroParallax(
        context: Context,
        enabled: Boolean,
    ) {
        prefs(context).edit().putBoolean(KEY_GYRO, enabled).apply()
    }

    fun setAutoRotate(
        context: Context,
        enabled: Boolean,
    ) {
        prefs(context).edit().putBoolean(KEY_AUTO_ROTATE, enabled).apply()
    }

    fun saveWeatherCache(
        context: Context,
        weatherCode: Int,
        tempC: Double,
        fetchedAtMillis: Long,
    ) {
        prefs(context)
            .edit()
            .putInt(KEY_WEATHER_CODE, weatherCode)
            .putFloat(KEY_TEMP_C, tempC.toFloat())
            .putLong(KEY_LAST_FETCH, fetchedAtMillis)
            .apply()
    }
}
