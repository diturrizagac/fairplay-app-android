package com.iturrizaga.fairplay.features.passwordrecovery

import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.fakes.FakePasswordRecoveryAPI
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PasswordRecoveryContractFakeTest {
    @Test fun `AC-11 contract fake accepts only 123456`() = runBlocking {
        val fake = FakePasswordRecoveryAPI()
        fake.forgotPassword("player@example.com")
        fake.resetPassword("player@example.com", "123456", "password")
        val error = try {
            fake.resetPassword("player@example.com", "000000", "password")
            null
        } catch (e: APIError.Conflict) { e }
        assertEquals("INVALID_OR_EXPIRED_CODE", error?.code)
    }
}
