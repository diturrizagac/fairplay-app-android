package com.iturrizaga.fairplay.features.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignupRulesTest {
    @Test fun minimumIsEightCharacters() {
        assertEquals(8, SIGNUP_MIN_PASSWORD_LENGTH)
    }

    @Test fun sevenCharacterPasswordIsRejected() {
        assertFalse(canSignup("Ana", "ana@example.com", "1234567", "1234567"))
    }

    @Test fun eightCharacterPasswordIsAccepted() {
        assertTrue(canSignup("Ana", "ana@example.com", "12345678", "12345678"))
    }

    @Test fun mismatchedConfirmationIsRejected() {
        assertFalse(canSignup("Ana", "ana@example.com", "12345678", "12345679"))
    }

    @Test fun missingNameOrEmailIsRejected() {
        assertFalse(canSignup("", "ana@example.com", "12345678", "12345678"))
        assertFalse(canSignup("Ana", "", "12345678", "12345678"))
    }
}
