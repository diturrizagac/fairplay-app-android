package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.auth.AppSession
import com.iturrizaga.fairplay.features.appconfig.AppConfigAction
import com.iturrizaga.fairplay.features.deeplink.DeepLinkAction
import com.iturrizaga.fairplay.features.passwordrecovery.PasswordRecoveryAction
import com.iturrizaga.fairplay.features.matchshare.MatchShareAction
import com.iturrizaga.fairplay.features.paymentsetup.PaymentSetupAction
import com.iturrizaga.fairplay.features.pay.PayAction
import com.iturrizaga.fairplay.features.paymentstatus.PaymentStatusAction
import com.iturrizaga.fairplay.features.paymentmethods.PaymentMethodsAction
import com.iturrizaga.fairplay.features.editprofile.EditProfileAction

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
        is AppAction.Auth -> authRoutes(state, action.action)
        is AppAction.AppConfig -> when (val loaded = action.action) {
            is AppConfigAction.Loaded -> if (loaded.generation == state.appConfig.generation) listOf(
                AppAction.Auth(AuthAction.SetPasswordRecovery(loaded.config.features.passwordRecovery)),
                AppAction.MatchRegistration(MatchRegistrationAction.SetPayments(loaded.config.features.payments)),
                AppAction.Profile(ProfileAction.SetPayments(loaded.config.features.payments))
            ) else emptyList()
            else -> emptyList()
        }
        is AppAction.DeepLink -> when (val a = action.action) {
            is DeepLinkAction.Open -> if (com.iturrizaga.fairplay.features.deeplink.slugFromUrl(a.url) != null && state.auth.session == AppSession.AUTHENTICATED && state.auth.currentUser?.playerId != null && state.deepLink.pendingSlug != null) listOf(AppAction.DeepLink(DeepLinkAction.Fetch(state.deepLink.pendingSlug))) else emptyList()
            is DeepLinkAction.Found -> if (state.auth.session == AppSession.AUTHENTICATED && state.deepLink.pendingSlug == a.slug && !state.deepLink.error) listOf(
                AppAction.DeepLink(DeepLinkAction.Dismiss), AppAction.MatchRegistration(MatchRegistrationAction.Show(a.match)), push(AppRoute.MatchRegistration)
            ) else emptyList()
            else -> emptyList()
        }
        else -> emptyList()
    }

private fun authRoutes(state: AppState, action: AuthAction): List<AppAction> = when (action) {
    // Login/restore success: onboarding if there's no player profile yet, else home.
    is AuthAction.LoginSuccess -> {
        val followUp = listOf(AppAction.AppConfig(AppConfigAction.Load)) + (state.deepLink.pendingSlug?.takeIf { action.user.playerId != null }?.let { listOf(AppAction.DeepLink(DeepLinkAction.Fetch(it))) } ?: emptyList())
        val mirrorUser = AppAction.MatchList(MatchListAction.SetCurrentUser(action.user.id, action.user.isAdmin))
        if (action.user.playerId == null) listOf(
            mirrorUser,
            AppAction.Onboarding(OnboardingAction.Setup(action.user, action.token, action.accountCreated)),
            push(AppRoute.Onboarding)
        ) + followUp else listOf(mirrorUser, AppAction.Navigation(NavigationAction.ClearStack)) + followUp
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
        AppAction.MatchFinish(MatchFinishAction.Reset),
        AppAction.PasswordRecovery(PasswordRecoveryAction.Reset),
        AppAction.MatchShare(MatchShareAction.Reset),
        AppAction.PaymentSetup(PaymentSetupAction.Reset),
        AppAction.Pay(PayAction.Reset),
        AppAction.PaymentStatus(PaymentStatusAction.Reset),
        AppAction.PaymentMethods(PaymentMethodsAction.Reset),
        AppAction.EditProfile(EditProfileAction.Reset)
        // An invitation opened with an expired token must survive until the next login.
    ) + if (action is AuthAction.SessionExpired) emptyList() else listOf(AppAction.DeepLink(DeepLinkAction.Reset))
    else -> emptyList()
}

