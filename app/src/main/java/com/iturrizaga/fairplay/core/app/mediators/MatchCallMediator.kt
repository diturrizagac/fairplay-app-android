package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.navigation.AppSheet
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.paymentsetup.PaymentSetupAction
import com.iturrizaga.fairplay.features.pay.PayAction
import com.iturrizaga.fairplay.features.paymentstatus.PaymentStatusAction
import com.iturrizaga.fairplay.features.onboarding.OnboardingAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState

private val pop = AppAction.Navigation(NavigationAction.Pop)

fun matchCallMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
        is AppAction.MatchRegistration -> when (val a = action.action) {
            is MatchRegistrationAction.ConfirmSuccess -> listOf(
                AppAction.MatchList(MatchListAction.UpdateMatch(a.match)),
                AppAction.MatchList(MatchListAction.MarkRegistered(a.match.id))
            ) + if (state.matchRegistration.payments && a.match.payment?.myStatus == "pending") listOf(
                AppAction.Pay(PayAction.Load(a.match)),
                AppAction.Navigation(NavigationAction.PresentSheet(AppSheet.Pay))
            ) else emptyList()
            is MatchRegistrationAction.UnregisterSuccess -> {
                val match = a.match.copy(registeredPlayers = a.match.registeredPlayers.filterNot { it.userId == state.auth.currentUser?.id })
                listOf(AppAction.MatchList(MatchListAction.UpdateMatch(match)), AppAction.MatchList(MatchListAction.Refresh), pop)
            }
            is MatchRegistrationAction.ConfirmFailure -> if (a.error in setOf("MATCH_FULL", "INVALID_MATCH_STATE", "MATCH_DATE_IN_PAST")) listOf(AppAction.MatchRegistration(MatchRegistrationAction.Reload())) else emptyList()
            is MatchRegistrationAction.WaitlistFailure -> if (a.error in com.iturrizaga.fairplay.features.matchregistration.waitlistOutdatedErrors && state.matchRegistration.waitlistErrorEventId == a.eventId) listOf(AppAction.MatchRegistration(MatchRegistrationAction.Reload())) else emptyList()
            is MatchRegistrationAction.OpenProfile -> {
                val user = state.auth.currentUser
                val token = state.auth.token
                if (user != null && token != null) listOf(AppAction.Onboarding(OnboardingAction.Setup(user, token)), AppAction.Navigation(NavigationAction.Push(AppRoute.Onboarding))) else emptyList()
            }
            is MatchRegistrationAction.ShowPay -> if (state.appConfig.config.features.payments && a.match.payment?.myStatus == "pending") listOf(AppAction.Pay(PayAction.Load(a.match)), AppAction.Navigation(NavigationAction.PresentSheet(AppSheet.Pay))) else emptyList()
            is MatchRegistrationAction.ShowPaymentSetup -> if (state.appConfig.config.features.payments && a.match.payment != null) listOf(AppAction.PaymentStatus(PaymentStatusAction.Load(a.match)), AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentStatus))) else if (state.appConfig.config.features.payments) listOf(
                AppAction.PaymentSetup(PaymentSetupAction.Load(a.match)),
                AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentSetup))
            ) else emptyList()
            is MatchRegistrationAction.ShowFinish -> listOf(
                AppAction.MatchList(MatchListAction.ShowFinish(a.match))
            )
            is MatchRegistrationAction.Cancel -> listOf(pop)
            else -> emptyList()
        }
        else -> emptyList()
    }

