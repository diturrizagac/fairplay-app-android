package com.iturrizaga.fairplay.core.network

import com.iturrizaga.fairplay.BuildConfig
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.fakes.ContractFakeAPIClient

fun createApiClient(environment: AppEnvironment, language: () -> Language): APIClient =
    if (BuildConfig.FAIRPLAY_API == "fake") ContractFakeAPIClient() else HttpAPIClient(environment, language)
