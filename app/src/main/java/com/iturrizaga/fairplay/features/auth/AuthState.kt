package com.iturrizaga.fairplay.features.auth

data class AuthState(
    val restoreError: AuthError? = null,
    val restoreErrorEvent: String? = null,
    val recoveryMessage: Long = 0,
    val showRecoveryMessage: Boolean = false,
    val passwordRecovery: Boolean = false,
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    val isSessionExpired: Boolean = false,
    val currentUser: AuthUser? = null,
    val token: String? = null,
    val session: AppSession = AppSession.UNAUTHENTICATED
)

data class AuthUser(
    val id: String,
    val email: String,
    val name: String = "",
    val isAdmin: Boolean = false,
    val playerId: String? = null
)

/** Why a sign-in or sign-up was not completed. The screens choose the text. */
enum class AuthError { OFFLINE, INVALID_CREDENTIALS, DUPLICATE_EMAIL, INVALID_EMAIL, INVALID_PASSWORD, RATE_LIMITED, SERVER }

enum class AppSession { RESTORING, AUTHENTICATED, UNAUTHENTICATED }
