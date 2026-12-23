package com.iturrizaga.fairplay.support

import com.iturrizaga.fairplay.core.network.config.ConfigAPI

class FakeConfigAPI : ConfigAPI { override suspend fun fetchConfig() = com.iturrizaga.fairplay.core.models.AppConfig() }
