package com.iturrizaga.fairplay.core.network.passwordrecovery

import org.junit.Test

class PasswordRecoveryDecodingTest {
    @Test fun `AC-11 forgot decodes contract 202 example`() { decodeForgotResponse("{}") }
    @Test fun `AC-11 reset decodes contract 204 empty body`() { decodeResetResponse("") }
}
