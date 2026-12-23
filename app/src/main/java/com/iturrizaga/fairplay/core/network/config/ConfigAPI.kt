package com.iturrizaga.fairplay.core.network.config
import com.iturrizaga.fairplay.core.models.AppConfig
import com.iturrizaga.fairplay.core.network.HttpTransport
import com.iturrizaga.fairplay.core.network.toAppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
interface ConfigAPI { suspend fun fetchConfig(): AppConfig }
class HttpConfigAPI(private val transport: HttpTransport) : ConfigAPI {
    override suspend fun fetchConfig(): AppConfig = withContext(Dispatchers.IO) {
        org.json.JSONObject(transport.send("GET", "/config", authorized = false)).toAppConfig()
    }
}
