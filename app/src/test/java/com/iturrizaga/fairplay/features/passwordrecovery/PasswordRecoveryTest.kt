package com.iturrizaga.fairplay.features.passwordrecovery

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState
import com.iturrizaga.fairplay.core.app.mediators.accessMediator
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.auth.AuthState
import com.iturrizaga.fairplay.support.FakeAPIClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PasswordRecoveryTest {
    @Test fun `AC-11 validation, resend timing and back retain appropriate data`() {
        var s = PasswordRecoveryState(email = "bad")
        s = passwordRecoveryReducer(s, PasswordRecoveryAction.Submit)
        assertTrue(s.emailError)
        s = s.copy(email = "player@example.com", checked = false)
        val start = PasswordRecoveryAction.Start(RecoveryRequest.SEND, 1, s.email, "", "")
        s = passwordRecoveryReducer(s, start)
        s = passwordRecoveryReducer(s, PasswordRecoveryAction.Sent(1, 1000))
        assertEquals(RecoveryStep.RESET, s.step)
        assertFalse(s.canResend)
        assertFalse(passwordRecoveryReducer(s, PasswordRecoveryAction.Tick(60999)).canResend)
        assertTrue(passwordRecoveryReducer(s, PasswordRecoveryAction.Tick(61000)).canResend)
        s = s.copy(code = "123456", password = "password", confirmation = "password")
        assertTrue(s.canSubmit)
        assertTrue(s.valid)
        val actions = accessMediator(AppState(passwordRecovery = s), AppAction.PasswordRecovery(PasswordRecoveryAction.Back))
        assertTrue(actions.single() is AppAction.PasswordRecovery)
        s = passwordRecoveryReducer(s, PasswordRecoveryAction.GoEmail)
        assertEquals("player@example.com", s.email)
        assertEquals("", s.password)
    }

    @Test fun `AC-11 failures keep inputs, retry repeats request and stale responses are ignored`() = runBlocking {
        var count = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun resetPassword(email: String, code: String, password: String) {
                count++
                assertEquals("player@example.com", email)
                assertEquals("654321", code)
                assertEquals("password", password)
                throw APIError.Conflict("invalid", "INVALID_OR_EXPIRED_CODE")
            }
        }
        val start = PasswordRecoveryAction.Start(RecoveryRequest.RESET, 1, "player@example.com", "654321", "password")
        var s = passwordRecoveryReducer(PasswordRecoveryState(step = RecoveryStep.RESET, email = start.email, code = start.code, password = start.password, confirmation = start.password), start)
        assertTrue(passwordRecoveryEffect(s, PasswordRecoveryAction.Submit, client).isEmpty())
        val failure = passwordRecoveryEffect(s, start, client).single()
        s = passwordRecoveryReducer(s, failure)
        assertTrue(s.codeError)
        assertEquals("password", s.password)
        val retry = passwordRecoveryEffect(s, PasswordRecoveryAction.Retry, client).single() as PasswordRecoveryAction.Start
        s = passwordRecoveryReducer(s, retry)
        passwordRecoveryEffect(s, retry, client)
        assertEquals(2, count)
        val back = passwordRecoveryReducer(s, PasswordRecoveryAction.GoEmail)
        assertEquals(back, passwordRecoveryReducer(back, PasswordRecoveryAction.Completed(retry.id)))
    }

    @Test fun `AC-12 disabled flag prevents recovery navigation`() {
        assertTrue(accessMediator(AppState(auth = AuthState(passwordRecovery = false)), AppAction.Auth(AuthAction.OpenRecovery)).isEmpty())
        assertEquals(2, accessMediator(AppState(auth = AuthState(passwordRecovery = true)), AppAction.Auth(AuthAction.OpenRecovery)).size)
    }
    @Test fun `AC-11 successful reset returns to login and creates distinct toast events`() {
        val action = PasswordRecoveryAction.Completed(4)
        val state = AppState(passwordRecovery = PasswordRecoveryState(loading = true, requestId = 4))
        val finished = state.copy(passwordRecovery = passwordRecoveryReducer(state.passwordRecovery, action))
        val actions = accessMediator(finished, AppAction.PasswordRecovery(action))
        assertTrue(actions.any { it == AppAction.Auth(AuthAction.RecoveryCompleted) })
        assertTrue(actions.any { it is AppAction.Navigation })
        val first = com.iturrizaga.fairplay.features.auth.authReducer(AuthState(), AuthAction.RecoveryCompleted)
        val second = com.iturrizaga.fairplay.features.auth.authReducer(first, AuthAction.RecoveryCompleted)
        assertTrue(second.recoveryMessage > first.recoveryMessage)
        assertTrue(second.showRecoveryMessage)
    }

    @Test fun `AC-11 duplicate starts do not invoke a second request`() = runBlocking {
        var count = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun forgotPassword(email: String) { count++ }
        }
        val first = PasswordRecoveryAction.Start(RecoveryRequest.SEND, 1, "player@example.com", "", "")
        val duplicate = PasswordRecoveryAction.Start(RecoveryRequest.SEND, 1, "player@example.com", "", "")
        val state = passwordRecoveryReducer(passwordRecoveryReducer(PasswordRecoveryState(), first), duplicate)
        assertTrue(passwordRecoveryEffect(state, duplicate, client).isEmpty())
        passwordRecoveryEffect(state, first, client)
        assertEquals(1, count)
    }

}
