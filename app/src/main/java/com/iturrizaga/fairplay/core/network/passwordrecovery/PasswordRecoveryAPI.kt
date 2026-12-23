package com.iturrizaga.fairplay.core.network.passwordrecovery

import com.iturrizaga.fairplay.core.network.HttpTransport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

interface PasswordRecoveryAPI {
    suspend fun forgotPassword(email: String)
    suspend fun resetPassword(email: String, code: String, password: String)
}

class HttpPasswordRecoveryAPI(private val transport: HttpTransport) : PasswordRecoveryAPI {
    override suspend fun forgotPassword(email: String) = withContext(Dispatchers.IO) {
        decodeForgotResponse(transport.send("POST", "/auth/password/forgot", JSONObject().put("email", email), authorized = false))
    }
    override suspend fun resetPassword(email: String, code: String, password: String) = withContext(Dispatchers.IO) {
        decodeResetResponse(transport.send("POST", "/auth/password/reset", JSONObject().put("email", email).put("code", code).put("password", password), authorized = false))
    }
}

internal fun decodeForgotResponse(body: String) { JSONObject(body) }
internal fun decodeResetResponse(body: String) { require(body.isEmpty()) }
