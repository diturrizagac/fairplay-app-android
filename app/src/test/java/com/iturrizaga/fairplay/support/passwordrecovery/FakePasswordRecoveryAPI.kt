package com.iturrizaga.fairplay.support

import com.iturrizaga.fairplay.core.network.passwordrecovery.PasswordRecoveryAPI

class FakePasswordRecoveryAPI : PasswordRecoveryAPI {
    var forgotCalls = 0
    var resetCalls = 0
    var failure: Exception? = null
    override suspend fun forgotPassword(email: String) { forgotCalls++; failure?.let { throw it } }
    override suspend fun resetPassword(email: String, code: String, password: String) { resetCalls++; failure?.let { throw it } }
}
