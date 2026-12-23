package com.iturrizaga.fairplay.features.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignupRulesTest {
    @Test fun `02-1 02-2 02-4 login availability follows content and loading`() {
        assertFalse(canLogin("", "password", false))
        assertTrue(canLogin("ana@example.com", "password", false))
        assertFalse(canLogin("ana@example.com", "password", true))
    }

    @Test fun `02-3 and 04-3 invalid fields are detected together`() {
        val errors = signupErrors("Ana", "invalid", "short", "different")
        assertTrue(errors.email)
        assertTrue(errors.password)
        assertTrue(errors.confirmation)
    }

    @Test fun minimumIsEightCharacters() {
        assertEquals(8, SIGNUP_MIN_PASSWORD_LENGTH)
    }

    @Test fun sevenCharacterPasswordIsRejected() {
        assertTrue(canSignup("Ana", "ana@example.com", "1234567", "1234567"))
        assertTrue(signupErrors("Ana", "ana@example.com", "1234567", "1234567").password)
    }

    @Test fun eightCharacterPasswordIsAccepted() {
        assertTrue(canSignup("Ana", "ana@example.com", "12345678", "12345678"))
    }

    @Test fun mismatchedConfirmationIsRejected() {
        assertTrue(canSignup("Ana", "ana@example.com", "12345678", "12345679"))
        assertTrue(signupErrors("Ana", "ana@example.com", "12345678", "12345679").confirmation)
    }

    @Test fun missingNameOrEmailIsRejected() {
        assertFalse(canSignup("", "ana@example.com", "12345678", "12345678"))
        assertFalse(canSignup("Ana", "", "12345678", "12345678"))
    }
    @Test fun `04-3 password byte limit counts UTF-8 bytes`() {
        assertTrue(canSignup("Ana", "ana@example.com", "é".repeat(36), "é".repeat(36)))
        assertTrue(signupErrors("Ana", "ana@example.com", "é".repeat(37), "é".repeat(37)).passwordTooLong)
    }
}
