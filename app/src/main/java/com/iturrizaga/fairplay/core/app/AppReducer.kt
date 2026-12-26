package com.iturrizaga.fairplay.core.app

import com.iturrizaga.fairplay.features.passwordrecovery.*
import com.iturrizaga.fairplay.features.matchshare.*
import com.iturrizaga.fairplay.features.paymentsetup.*
import com.iturrizaga.fairplay.features.pay.*
import com.iturrizaga.fairplay.features.paymentstatus.*
import com.iturrizaga.fairplay.features.paymentmethods.*
import com.iturrizaga.fairplay.features.editprofile.*
import com.iturrizaga.fairplay.features.appconfig.*
import com.iturrizaga.fairplay.features.deeplink.*
import com.iturrizaga.fairplay.features.auth.authReducer
import com.iturrizaga.fairplay.features.matchcreation.matchCreationReducer
import com.iturrizaga.fairplay.features.matchfinish.matchFinishReducer
import com.iturrizaga.fairplay.features.matchregistration.matchRegistrationReducer
import com.iturrizaga.fairplay.features.matches.matchListReducer
import com.iturrizaga.fairplay.features.navigation.*
import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.onboarding.onboardingReducer
import com.iturrizaga.fairplay.features.players.playerDetailReducer
import com.iturrizaga.fairplay.features.players.playerListReducer
import com.iturrizaga.fairplay.features.profile.profileReducer
import com.iturrizaga.fairplay.features.teamarrangement.teamArrangementReducer

fun appReducer(state: AppState, action: AppAction): AppState = when (action) {
    is AppAction.PaymentReported -> state.copy(paymentReportedId = action.eventId)
    AppAction.PaymentMessageShown -> state.withoutPaymentMessages()
    is AppAction.PaymentPreviousFeeWarning -> state.copy(paymentPreviousFeeWarningId = action.eventId)
    is AppAction.Navigation ->
        if (!state.appConfig.config.features.payments && action.action.opensPayments()) state
        else {
            val next = state.copy(navigation = navigationReducer(state.navigation, action.action))
            // A message belongs to the screen it was shown on.
            if (next.navigation.stack == state.navigation.stack) next else next.withoutPaymentMessages()
        }
    is AppAction.Auth -> {
        val next = state.copy(auth = authReducer(state.auth, action.action))
        when (action.action) {
            is AuthAction.Logout, is AuthAction.SessionExpired, is AuthAction.AccountDeleted -> next.withoutPaymentMessages()
            else -> next
        }
    }
    is AppAction.Onboarding      -> state.copy(onboarding      = onboardingReducer(state.onboarding, action.action))
    is AppAction.PlayerList      -> state.copy(playerList      = playerListReducer(state.playerList, action.action))
    is AppAction.PlayerDetail    -> state.copy(playerDetail    = playerDetailReducer(state.playerDetail, action.action))
    is AppAction.Profile         -> state.copy(profile         = profileReducer(state.profile, action.action))
    is AppAction.MatchList       -> state.copy(matchList       = matchListReducer(state.matchList, action.action))
    is AppAction.MatchRegistration -> state.copy(matchRegistration = matchRegistrationReducer(state.matchRegistration, action.action))
    is AppAction.MatchCreation   -> state.copy(matchCreation   = matchCreationReducer(state.matchCreation, action.action))
    is AppAction.TeamArrangement -> state.copy(teamArrangement = teamArrangementReducer(state.teamArrangement, action.action))
    is AppAction.MatchFinish     -> state.copy(matchFinish     = matchFinishReducer(state.matchFinish, action.action))
    is AppAction.PasswordRecovery -> state.copy(passwordRecovery = passwordRecoveryReducer(state.passwordRecovery, action.action))
    is AppAction.MatchShare -> state.copy(matchShare = matchShareReducer(state.matchShare, action.action))
    is AppAction.PaymentSetup -> state.copy(paymentSetup = paymentSetupReducer(state.paymentSetup, action.action))
    is AppAction.Pay -> state.copy(pay = payReducer(state.pay, action.action))
    is AppAction.PaymentStatus -> state.copy(paymentStatus = paymentStatusReducer(state.paymentStatus, action.action))
    is AppAction.PaymentMethods -> state.copy(paymentMethods = paymentMethodsReducer(state.paymentMethods, action.action))
    is AppAction.EditProfile -> state.copy(editProfile = editProfileReducer(state.editProfile, action.action))
    is AppAction.AppConfig -> {
        val config = appConfigReducer(state.appConfig, action.action)
        if (action.action is AppConfigAction.Loaded && action.action.generation == state.appConfig.generation && !config.config.features.payments) {
            state.copy(appConfig = config, navigation = state.navigation.copy(stack = state.navigation.stack.filterNot { it in paymentRoutes }, pendingPush = state.navigation.pendingPush?.takeUnless { it in paymentRoutes }, sheet = state.navigation.sheet?.takeUnless { it == AppSheet.Pay }), paymentMethods = PaymentMethodsState(), paymentSetup = PaymentSetupState(), pay = PayState(), paymentStatus = PaymentStatusState()).withoutPaymentMessages()
        } else state.copy(appConfig = config)
    }
    is AppAction.DeepLink -> state.copy(deepLink = deepLinkReducer(state.deepLink, action.action))
    is AppAction.SetLanguage     -> state.copy(language        = action.language)
}

private fun AppState.withoutPaymentMessages() = copy(paymentReportedId = null, paymentPreviousFeeWarningId = null)

private fun NavigationAction.opensPayments() =
    (this is NavigationAction.Push && route in paymentRoutes) ||
        (this is NavigationAction.PresentSheet && sheet == AppSheet.Pay)
