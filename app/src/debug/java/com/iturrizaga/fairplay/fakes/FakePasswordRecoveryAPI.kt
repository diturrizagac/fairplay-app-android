package com.iturrizaga.fairplay.fakes

import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.core.network.passwordrecovery.PasswordRecoveryAPI

class FakePasswordRecoveryAPI : PasswordRecoveryAPI {
    override suspend fun forgotPassword(email: String) = Unit
    override suspend fun resetPassword(email: String, code: String, password: String) {
        if (code != "123456") throw APIError.Conflict("Invalid or expired code", "INVALID_OR_EXPIRED_CODE")
    }
}
