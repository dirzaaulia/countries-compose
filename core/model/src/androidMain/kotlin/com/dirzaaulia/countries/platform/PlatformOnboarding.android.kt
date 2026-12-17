package com.dirzaaulia.countries.platform

import android.content.Context

var platformOnboardingContext: Context? = null

private const val PREFS_NAME = "countries_onboarding_settings"
private const val KEY_ONBOARDING_COMPLETED = "key_onboarding_completed"

@Volatile
private var cachedCompleted: Boolean? = null

actual fun isFirstLaunchOnboardingCompleted(): Boolean {
    cachedCompleted?.let { return it }
    val ctx = platformOnboardingContext ?: return false
    val completed =
        ctx
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ONBOARDING_COMPLETED, false)
    cachedCompleted = completed
    return completed
}

actual fun markFirstLaunchOnboardingCompleted() {
    cachedCompleted = true
    val ctx = platformOnboardingContext ?: return
    ctx
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_ONBOARDING_COMPLETED, true)
        .apply()
}
