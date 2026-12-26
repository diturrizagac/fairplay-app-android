package com.iturrizaga.fairplay.core.network

import com.iturrizaga.fairplay.core.localization.Language
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class HttpTransport(
    environment: AppEnvironment,
    private val languageProvider: () -> Language = { Language.ENGLISH },
    private val open: (URL) -> HttpURLConnection = { it.openConnection() as HttpURLConnection }
) {
    var token: String? = null
    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val unauthorizedEvents: Flow<Unit> = _unauthorizedEvents.asSharedFlow()
    private val baseUrl = environment.baseUrl

    // MARK: - HTTP

    internal fun getObject(path: String): JSONObject = JSONObject(send("GET", path))

    internal fun getArray(path: String): JSONArray = JSONArray(send("GET", path))

    internal fun postObject(path: String, body: JSONObject?, authorized: Boolean = true): JSONObject =
        JSONObject(send("POST", path, body, authorized))

    // Android's HttpURLConnection accepts PATCH; the desktop JVM's does not, so HttpPatchTest runs on a device.
    internal fun patchObject(path: String, body: JSONObject): JSONObject = JSONObject(send("PATCH", path, body))

    internal fun putObject(path: String, body: JSONObject): JSONObject = JSONObject(send("PUT", path, body))

    internal fun deleteObject(path: String): JSONObject = JSONObject(send("DELETE", path))

    internal fun postVoid(path: String) {
        send("POST", path)
    }

    internal fun deleteRequest(path: String) {
        send("DELETE", path)
    }

    internal fun send(
        method: String,
        path: String,
        body: JSONObject? = null,
        authorized: Boolean = true,
        reportUnauthorized: Boolean = true
    ): String {
        val conn = open(URL(baseUrl + path))
        try {
            conn.requestMethod = method
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("Accept-Language", languageProvider().code)
            if (authorized) token?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            val bodyStr = body?.toString()
            NetworkLogger.logRequest(method, conn.url.toString(), conn.requestProperties.mapValues { it.value.joinToString() }, bodyStr)
            if (bodyStr != null) {
                conn.doOutput = true
                conn.outputStream.bufferedWriter().use { it.write(bodyStr) }
            }
            val code = conn.responseCode
            val response = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.readText() ?: ""
            NetworkLogger.logResponse(code, conn.url.toString(), response)
            validate(code, response, reportUnauthorized = reportUnauthorized && authorized && token != null)
            return response
        } finally {
            conn.disconnect()
        }
    }

    internal fun validate(code: Int, body: String, reportUnauthorized: Boolean) {
        if (code in 200..299) return
        when (code) {
            401 -> {
                if (reportUnauthorized) _unauthorizedEvents.tryEmit(Unit)
                throw APIError.Unauthorized()
            }
            else -> {
                val errorCode = parseErrorCode(body)
                // Other 404 codes (NOT_REGISTERED, FEATURE_DISABLED) are not a missing resource.
                if (code == 404 && (errorCode == null || errorCode.endsWith("_NOT_FOUND"))) throw APIError.NotFound()
                val errorDesc = parseErrorDescription(body)
                if (errorDesc != null || (code == 422 && errorCode == "VALIDATION_ERROR")) {
                    throw APIError.Conflict(errorDesc ?: "", errorCode, code)
                }
                throw APIError.ServerError(code)
            }
        }
    }

    internal fun parseErrorDescription(body: String): String? = parseErrorField(body, "error_description")

    internal fun parseErrorCode(body: String): String? = parseErrorField(body, "error_code")

    private fun parseErrorField(body: String, field: String): String? = try {
        JSONObject(body).optString(field).takeIf { it.isNotEmpty() }
    } catch (_: Exception) {
        null
    }
}
