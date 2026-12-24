package com.iturrizaga.fairplay.features.auth

sealed class AuthAction {
    data class SetPasswordRecovery(val enabled: Boolean) : AuthAction()
    data object OpenRecovery : AuthAction()
    data object RecoveryCompleted : AuthAction()
    data object DismissRecoveryMessage : AuthAction()
    data object OnTask : AuthAction()
    data object RestoreFailure : AuthAction()
    data class RestoreCheckFailed(val error: AuthError, val eventId: String = java.util.UUID.randomUUID().toString()) : AuthAction()
    data object RestoreExpired : AuthAction()
    data class Signup(val email: String, val password: String, val name: String) : AuthAction()
    data class Login(val email: String, val password: String) : AuthAction()
    data class LoginSuccess(val user: AuthUser, val token: String, val accountCreated: Boolean = false) : AuthAction()
    data class LoginFailure(val error: AuthError) : AuthAction()
    data object Logout : AuthAction()
    data object SessionExpired : AuthAction()
    /** The server deleted the account; its token is no longer valid, so no logout call is made. */
    data object AccountDeleted : AuthAction()
    data object ClearError : AuthAction()
}
