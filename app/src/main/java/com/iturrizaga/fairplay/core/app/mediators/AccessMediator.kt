package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.onboarding.OnboardingAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState


fun accessMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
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
        if (user == null || token == null) listOf(AppAction.Navigation(NavigationAction.ClearStack))
        else listOf(AppAction.Auth(AuthAction.LoginSuccess(user.copy(playerId = action.playerId), token)))
    }
    else -> emptyList()
}

