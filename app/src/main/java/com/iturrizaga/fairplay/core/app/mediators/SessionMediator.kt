package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.onboarding.OnboardingAction
import com.iturrizaga.fairplay.features.players.PlayerDetailAction
import com.iturrizaga.fairplay.features.players.PlayerListAction
import com.iturrizaga.fairplay.features.profile.ProfileAction
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState

private fun push(route: AppRoute) = AppAction.Navigation(NavigationAction.Push(route))

fun sessionMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
        is AppAction.Auth -> authRoutes(action.action)
        else -> emptyList()
    }

private fun authRoutes(action: AuthAction): List<AppAction> = when (action) {
    // Login/restore success: onboarding if there's no player profile yet, else home.
    is AuthAction.LoginSuccess -> {
        val mirrorUser = AppAction.MatchList(MatchListAction.SetCurrentUser(action.user.id, action.user.isAdmin))
        if (action.user.playerId == null) listOf(
            mirrorUser,
            AppAction.Onboarding(OnboardingAction.Setup(action.user, action.token)),
            push(AppRoute.Onboarding)
        ) else listOf(mirrorUser, AppAction.Navigation(NavigationAction.ClearStack))
    }
    // Back to initial state so the next account never sees this one's data.
    is AuthAction.Logout, is AuthAction.SessionExpired, is AuthAction.AccountDeleted -> listOf(
        AppAction.Navigation(NavigationAction.ClearStack),
        AppAction.Onboarding(OnboardingAction.Reset),
        AppAction.PlayerList(PlayerListAction.Reset),
        AppAction.PlayerDetail(PlayerDetailAction.Reset),
        AppAction.Profile(ProfileAction.Reset),
        AppAction.MatchList(MatchListAction.Reset),
        AppAction.MatchRegistration(MatchRegistrationAction.Reset),
        AppAction.MatchCreation(MatchCreationAction.Reset),
        AppAction.TeamArrangement(TeamArrangementAction.Reset),
        AppAction.MatchFinish(MatchFinishAction.Reset)
    )
    else -> emptyList()
}

