package com.iturrizaga.fairplay.core.network

import android.util.Log
import com.iturrizaga.fairplay.BuildConfig
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

private const val TAG = "NetworkLogger"

// Credentials, tokens and contact data never reach the log, at any depth.
private val SENSITIVE_KEYS = setOf(
    "password", "confirm_password", "code", "email", "phone", "display_name", "token", "access_token"
)

object NetworkLogger {
    /** Replaced in JVM tests, where android.util.Log does not exist. */
    internal var write: (String) -> Unit = { Log.d(TAG, it) }

    fun logRequest(method: String, url: String, headers: Map<String, String>, body: String?) {
        if (!BuildConfig.DEBUG) return

        val sb = StringBuilder("→ $method $url\n")

        headers
            .filterKeys { it != "Authorization" }
            .forEach { (k, v) -> sb.append("  $k: $v\n") }

        if (body != null) {
            sb.append(describe(body))
        }

        write(sb.toString().trimEnd())
    }

    fun logResponse(statusCode: Int, url: String, body: String) {
        if (!BuildConfig.DEBUG) return

        val sb = StringBuilder("← $statusCode $url\n")
        if (body.isNotEmpty()) sb.append(describe(body))

        write(sb.toString().trimEnd())
    }

    internal fun describe(body: String): String = try {
        when (val json = redact(JSONTokener(body).nextValue())) {
            is JSONObject -> json.toString(2)
            is JSONArray -> json.toString(2)
            else -> "<${body.length} characters, not JSON>"
        }
    } catch (_: JSONException) {
        "<${body.length} characters, not JSON>"
    }

    private fun redact(value: Any?): Any? {
        when (value) {
            is JSONObject -> value.keys().asSequence().toList().forEach { key ->
                value.put(key, if (key in SENSITIVE_KEYS) "***" else redact(value.get(key)))
            }
            is JSONArray -> for (i in 0 until value.length()) value.put(i, redact(value.get(i)))
        }
        return value
    }
}
