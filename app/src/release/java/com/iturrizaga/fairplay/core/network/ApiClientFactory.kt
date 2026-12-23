package com.iturrizaga.fairplay.core.network

import com.iturrizaga.fairplay.core.localization.Language

fun createApiClient(environment: AppEnvironment, language: () -> Language): APIClient =
    HttpAPIClient(environment, language)
