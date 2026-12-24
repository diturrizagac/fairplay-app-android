package com.iturrizaga.fairplay.features.auth

import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.FakeSessionStore
import com.iturrizaga.fairplay.support.makeUser
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.CompletableDeferred
import com.iturrizaga.fairplay.core.network.APIClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthEffectTest {
    private val restoring = AuthState(session = AppSession.RESTORING)

    @Test fun `SP-03 second session check while pending sends no request`() = runBlocking<Unit> {
        val started = CompletableDeferred<Unit>()
        val finish = CompletableDeferred<Unit>()
        var calls = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun fetchCurrentUser(): AuthUser {
                calls++
                started.complete(Unit)
                finish.await()
                return makeUser()
            }
        }
        val store = FakeSessionStore("stored")
        val first = async { authEffect(restoring, AuthAction.OnTask, client, store) }
        started.await()
        assertTrue(authEffect(restoring, AuthAction.OnTask, client, store).isEmpty())
        assertEquals(1, calls)
        finish.complete(Unit)
        assertEquals(listOf(AuthAction.LoginSuccess(makeUser(), "stored")), first.await())
    }

    @Test fun `02-4 second login while pending sends no request`() = runBlocking<Unit> {
        val started = CompletableDeferred<Unit>()
        val finish = CompletableDeferred<Unit>()
        var calls = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun login(email: String, password: String): Pair<AuthUser, String> {
                calls++
                started.complete(Unit)
                finish.await()
                return makeUser() to "token"
            }
        }
        val action = AuthAction.Login("ana@example.com", "password")
        val first = async { authEffect(AuthState(isLoading = true), action, client, FakeSessionStore()) }
        started.await()
        assertTrue(authEffect(AuthState(isLoading = true), action, client, FakeSessionStore()).isEmpty())
        assertEquals(1, calls)
        finish.complete(Unit)
        first.await()
    }

    @Test fun `03-2 02-5 02-6 04-5 failures map to typed errors by code`() {
        assertEquals(AuthError.INVALID_CREDENTIALS, APIError.Unauthorized().toAuthError())
        assertEquals(AuthError.OFFLINE, java.net.UnknownHostException().toAuthError())
        assertEquals(AuthError.SERVER, APIError.ServerError(503).toAuthError())
        assertEquals(AuthError.DUPLICATE_EMAIL, APIError.Conflict("any text", "EMAIL_ALREADY_REGISTERED").toAuthError())
        assertEquals(AuthError.INVALID_PASSWORD, APIError.Conflict("any text", "INVALID_PASSWORD").toAuthError())
        assertEquals(AuthError.RATE_LIMITED, APIError.Conflict("any text", "RATE_LIMITED").toAuthError())
        assertEquals(AuthError.SERVER, APIError.Conflict("any text").toAuthError())
    }

    @Test fun onTask_withoutStoredToken_fails() = runBlocking<Unit> {
        val actions = authEffect(restoring, AuthAction.OnTask, FakeAPIClient(), FakeSessionStore())
        assertEquals(listOf(AuthAction.RestoreFailure), actions)
    }

    @Test fun onTask_withValidToken_logsIn() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { currentUserResult = Result.success(makeUser()) }
        val actions = authEffect(restoring, AuthAction.OnTask, client, FakeSessionStore("stored"))
        assertEquals(listOf(AuthAction.LoginSuccess(makeUser(), "stored")), actions)
        assertEquals("stored", client.token)
    }

    @Test fun `03-1 rejected stored token clears it and shows expiry`() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { currentUserResult = Result.failure(APIError.Unauthorized()) }
        val store = FakeSessionStore("stale")
        val actions = authEffect(restoring, AuthAction.OnTask, client, store)
        assertEquals(listOf(AuthAction.RestoreExpired), actions)
        assertNull(store.token)
        assertNull(client.token)
    }

    @Test fun `SP-03 server failure keeps token and retries session check`() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { currentUserResult = Result.failure(APIError.ServerError(503)) }
        val store = FakeSessionStore("stored")
        val actions = authEffect(restoring, AuthAction.OnTask, client, store)
        assertEquals(AuthError.SERVER, (actions.single() as AuthAction.RestoreCheckFailed).error)
        assertEquals("stored", store.token)
        client.currentUserResult = Result.success(makeUser())
        assertEquals(listOf(AuthAction.LoginSuccess(makeUser(), "stored")), authEffect(restoring, AuthAction.OnTask, client, store))
    }

    @Test fun `SP-03 no answer within the limit keeps the token and offers a retry`() = runBlocking<Unit> {
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun fetchCurrentUser(): AuthUser = awaitCancellation()
        }
        val store = FakeSessionStore("stored")
        val actions = withTimeout(5_000) { authEffect(restoring, AuthAction.OnTask, client, store, restoreTimeoutMillis = 20) }
        assertEquals(AuthError.SERVER, (actions.single() as AuthAction.RestoreCheckFailed).error)
        assertEquals("stored", store.token)
    }

    @Test fun `SU-08 only a sign-up reports a created account`() = runBlocking<Unit> {
        val client = object : APIClient by FakeAPIClient() {
            override var token: String? = null
            override suspend fun signup(email: String, password: String, name: String) = makeUser() to "t"
            override suspend fun login(email: String, password: String) = makeUser() to "t"
        }
        val signup = authEffect(AuthState(), AuthAction.Signup("a@b.co", "password", "Ana"), client, FakeSessionStore())
        assertTrue((signup.single() as AuthAction.LoginSuccess).accountCreated)
        val login = authEffect(AuthState(), AuthAction.Login("a@b.co", "password"), client, FakeSessionStore())
        assertFalse((login.single() as AuthAction.LoginSuccess).accountCreated)
    }

    @Test fun onTask_whenNotRestoring_doesNothing() = runBlocking<Unit> {
        val actions = authEffect(
            AuthState(session = AppSession.AUTHENTICATED), AuthAction.OnTask, FakeAPIClient(), FakeSessionStore("stored")
        )
        assertTrue(actions.isEmpty())
    }

    @Test fun loginSuccess_persistsToken() = runBlocking<Unit> {
        val client = FakeAPIClient()
        val store = FakeSessionStore()
        authEffect(AuthState(), AuthAction.LoginSuccess(makeUser(), "new"), client, store)
        assertEquals("new", store.token)
        assertEquals("new", client.token)
    }

    @Test fun logout_clearsTokenEverywhere() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { token = "t" }
        val store = FakeSessionStore("t")
        authEffect(AuthState(), AuthAction.Logout, client, store)
        assertTrue(client.logoutCalled)
        assertNull(client.token)
        assertNull(store.token)
    }

    @Test fun accountDeleted_clearsTokenWithoutCallingServer() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { token = "t" }
        val store = FakeSessionStore("t")
        authEffect(AuthState(), AuthAction.AccountDeleted, client, store)
        assertFalse(client.logoutCalled)
        assertNull(client.token)
        assertNull(store.token)
    }

    @Test fun sessionExpired_clearsTokenWithoutCallingServer() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { token = "t" }
        val store = FakeSessionStore("t")
        authEffect(AuthState(), AuthAction.SessionExpired, client, store)
        assertFalse(client.logoutCalled)
        assertNull(client.token)
        assertNull(store.token)
    }
}
