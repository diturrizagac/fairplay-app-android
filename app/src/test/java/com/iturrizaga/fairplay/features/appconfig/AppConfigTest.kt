package com.iturrizaga.fairplay.features.appconfig

import com.iturrizaga.fairplay.core.models.AppConfig
import com.iturrizaga.fairplay.core.models.FeatureFlags
import com.iturrizaga.fairplay.core.network.config.ConfigAPI
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AppConfigTest {
    private val enabled = AppConfig(FeatureFlags(payments = true))

    @Test fun failedReloadKeepsTheLastConfig() = runBlocking {
        val loading = appConfigReducer(AppConfigState(config = enabled), AppConfigAction.Load)
        assertEquals(enabled, loading.config)
        val failing = object : ConfigAPI { override suspend fun fetchConfig(): AppConfig = error("offline") }
        val failure = appConfigEffect(loading, AppConfigAction.Load, failing).single()
        assertEquals(enabled, appConfigReducer(loading, failure).config)
    }

    @Test fun staleResponseIsIgnored() {
        val first = appConfigReducer(AppConfigState(), AppConfigAction.Load)
        val second = appConfigReducer(first, AppConfigAction.Load)
        val stale = AppConfigAction.Loaded(enabled, first.generation)
        assertEquals(AppConfig(), appConfigReducer(second, stale).config)
    }
}
