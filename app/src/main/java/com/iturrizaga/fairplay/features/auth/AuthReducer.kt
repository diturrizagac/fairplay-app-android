package com.iturrizaga.fairplay.features.auth

fun authReducer(state: AuthState, action: AuthAction): AuthState = when (action) {
    is AuthAction.OpenRecovery -> state
    is AuthAction.RecoveryCompleted -> state.copy(recoveryMessage = state.recoveryMessage + 1, showRecoveryMessage = true)
    is AuthAction.DismissRecoveryMessage -> state.copy(showRecoveryMessage = false)
    is AuthAction.SetPasswordRecovery -> state.copy(passwordRecovery = action.enabled)
    is AuthAction.OnTask         -> state.copy(restoreError = null, restoreErrorEvent = null)
    is AuthAction.RestoreCheckFailed -> state.copy(restoreError = action.error, restoreErrorEvent = action.eventId)
    is AuthAction.RestoreFailure -> state.copy(session = AppSession.UNAUTHENTICATED)
    is AuthAction.RestoreExpired -> state.copy(session = AppSession.UNAUTHENTICATED, isSessionExpired = true)
    is AuthAction.Signup         -> state.copy(isLoading = true, error = null, isSessionExpired = false)
    is AuthAction.Login          -> state.copy(isLoading = true, error = null)
    is AuthAction.LoginSuccess   -> state.copy(
        isLoading = false,
        isSessionExpired = false,
        session = AppSession.AUTHENTICATED,
        currentUser = action.user,
        token = action.token
    )
    is AuthAction.LoginFailure   -> state.copy(isLoading = false, error = action.error)
    is AuthAction.Logout         -> AuthState(passwordRecovery = state.passwordRecovery)
    is AuthAction.AccountDeleted -> AuthState(passwordRecovery = state.passwordRecovery)
    is AuthAction.SessionExpired ->
        if (state.session == AppSession.AUTHENTICATED) AuthState(passwordRecovery = state.passwordRecovery, isSessionExpired = true) else state
    is AuthAction.ClearError     -> state.copy(error = null, isSessionExpired = false)
}
