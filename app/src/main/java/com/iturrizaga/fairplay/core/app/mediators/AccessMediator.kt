package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.passwordrecovery.PasswordRecoveryAction
import com.iturrizaga.fairplay.features.passwordrecovery.RecoveryStep
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.onboarding.OnboardingAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState


fun accessMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
        is AppAction.Auth -> if (action.action is AuthAction.OpenRecovery && state.auth.passwordRecovery) listOf(AppAction.PasswordRecovery(PasswordRecoveryAction.Reset), AppAction.Navigation(NavigationAction.Push(AppRoute.PasswordRecovery))) else emptyList()
        is AppAction.PasswordRecovery -> when (val a = action.action) {
            PasswordRecoveryAction.Back -> if (state.passwordRecovery.step == RecoveryStep.RESET) listOf(AppAction.PasswordRecovery(PasswordRecoveryAction.GoEmail)) else listOf(AppAction.PasswordRecovery(PasswordRecoveryAction.Reset), AppAction.Navigation(NavigationAction.Pop))
            is PasswordRecoveryAction.Completed -> if (state.passwordRecovery.completed && state.passwordRecovery.requestId == a.id) listOf(AppAction.Auth(AuthAction.RecoveryCompleted), AppAction.PasswordRecovery(PasswordRecoveryAction.Reset), AppAction.Navigation(NavigationAction.Pop)) else emptyList()
            else -> emptyList()
        }
        is AppAction.Onboarding -> onboardingRoutes(state, action.action)
        // 02 and 04 share the auth state: an error must not follow the player to the other screen.
        is AppAction.Navigation ->
            if (state.auth.error != null && (action.action is NavigationAction.Push || action.action is NavigationAction.Pop)) {
                listOf(AppAction.Auth(AuthAction.ClearError))
            } else emptyList()
        else -> emptyList()
    }

private fun onboardingRoutes(state: AppState, action: OnboardingAction): List<AppAction> = when (action) {
    // Profile created: complete the login with the new player id, which also clears navigation.
    is OnboardingAction.SubmitSuccess -> {
        val user = state.onboarding.pendingUser
        val token = state.onboarding.pendingToken
        val isLate = action.requestId != null && action.requestId != state.onboarding.completedRequestId
        if (isLate) emptyList()
        else if (user == null || token == null) listOf(AppAction.Navigation(NavigationAction.ClearStack))
        else listOf(AppAction.Auth(AuthAction.LoginSuccess(user.copy(playerId = action.playerId), token)))
    }
    else -> emptyList()
}

