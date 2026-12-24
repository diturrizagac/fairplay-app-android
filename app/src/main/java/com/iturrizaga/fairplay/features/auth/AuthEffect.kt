package com.iturrizaga.fairplay.features.auth

import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.core.session.SessionStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

private val authRequestMutex = Mutex()
private val restoreMutex = Mutex()

suspend fun authEffect(
    state: AuthState,
    action: AuthAction,
    client: APIClient,
    sessionStore: SessionStore,
    restoreTimeoutMillis: Long = 10_000
): List<AuthAction> = when (action) {
    is AuthAction.OnTask -> {
        if (state.session != AppSession.RESTORING || !restoreMutex.tryLock()) emptyList() else try {
            val token = sessionStore.loadToken()
            if (token == null) listOf(AuthAction.RestoreFailure) else {
                client.token = token
                try {
                    val user = withTimeoutOrNull(restoreTimeoutMillis) { client.fetchCurrentUser() }
                    if (user == null) listOf(AuthAction.RestoreCheckFailed(AuthError.SERVER))
                    else listOf(AuthAction.LoginSuccess(user, token))
                } catch (e: APIError.Unauthorized) {
                    sessionStore.clear()
                    client.token = null
                    listOf(AuthAction.RestoreExpired)
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { listOf(AuthAction.RestoreCheckFailed(e.toAuthError())) }
            }
        } finally { restoreMutex.unlock() }
    }
    is AuthAction.Signup -> {
        if (!authRequestMutex.tryLock()) emptyList() else try {
            val (user, token) = client.signup(action.email, action.password, action.name)
            client.token = token
            listOf(AuthAction.LoginSuccess(user, token, accountCreated = true))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            listOf(AuthAction.LoginFailure(e.toAuthError()))
        } finally {
            authRequestMutex.unlock()
        }
    }
    is AuthAction.Login -> {
        if (!authRequestMutex.tryLock()) emptyList() else try {
            val (user, token) = client.login(action.email, action.password)
            client.token = token
            listOf(AuthAction.LoginSuccess(user, token))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            listOf(AuthAction.LoginFailure(e.toAuthError()))
        } finally {
            authRequestMutex.unlock()
        }
    }
    is AuthAction.LoginSuccess -> {
        client.token = action.token
        sessionStore.save(action.token)
        emptyList()
    }
    is AuthAction.Logout -> {
        try {
            client.logout()
        } catch (e: Exception) {
            // logout failures are non-critical; always clear local state
        }
        client.token = null
        sessionStore.clear()
        emptyList()
    }
    is AuthAction.SessionExpired, is AuthAction.AccountDeleted -> {
        client.token = null
        sessionStore.clear()
        emptyList()
    }
    is AuthAction.OpenRecovery, is AuthAction.RecoveryCompleted, is AuthAction.DismissRecoveryMessage -> emptyList()
    is AuthAction.RestoreFailure, is AuthAction.RestoreCheckFailed, is AuthAction.RestoreExpired, is AuthAction.LoginFailure, is AuthAction.ClearError, is AuthAction.SetPasswordRecovery -> emptyList()
}
internal fun Exception.toAuthError(): AuthError = when (this) {
    is java.io.IOException, is APIError.NetworkFailure -> AuthError.OFFLINE
    is APIError.Unauthorized -> AuthError.INVALID_CREDENTIALS
    is APIError.Conflict -> when (code) {
        "EMAIL_ALREADY_REGISTERED" -> AuthError.DUPLICATE_EMAIL
        "INVALID_EMAIL" -> AuthError.INVALID_EMAIL
        "INVALID_PASSWORD" -> AuthError.INVALID_PASSWORD
        "RATE_LIMITED" -> AuthError.RATE_LIMITED
        else -> AuthError.SERVER
    }
    else -> AuthError.SERVER
}
