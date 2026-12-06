package com.iturrizaga.fairplay.core.network

import com.iturrizaga.fairplay.BuildConfig

/** API base URLs come from build.gradle.kts (API_BASE_URL_*), overridable per build. */
enum class AppEnvironment(val baseUrl: String) {
    LOCAL(BuildConfig.API_BASE_URL_LOCAL),
    DEV(BuildConfig.API_BASE_URL_DEV),
    PROD(BuildConfig.API_BASE_URL_PROD);

    companion object {
        /** Release builds always use PROD; see FAIRPLAY_ENV in app/build.gradle.kts. */
        val current: AppEnvironment = fromName(BuildConfig.FAIRPLAY_ENV)

        fun fromName(name: String): AppEnvironment =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: LOCAL
    }
}
