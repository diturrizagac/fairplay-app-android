package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.navigation.AppSheet
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.paymentsetup.PaymentSetupAction
import com.iturrizaga.fairplay.features.pay.PayAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState

private val pop = AppAction.Navigation(NavigationAction.Pop)

fun matchCallMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
        is AppAction.MatchRegistration -> when (val a = action.action) {
            is MatchRegistrationAction.ConfirmSuccess -> listOf(
                AppAction.MatchList(MatchListAction.UpdateMatch(a.match)),
                AppAction.MatchList(MatchListAction.MarkRegistered(a.match.id))
            ) + if (state.matchRegistration.payments && a.match.payment != null) listOf(
                AppAction.Pay(PayAction.Load(a.match)),
                AppAction.Navigation(NavigationAction.PresentSheet(AppSheet.Pay))
            ) else emptyList()
            is MatchRegistrationAction.ShowPaymentSetup -> listOf(
                AppAction.PaymentSetup(PaymentSetupAction.Load(a.match)),
                AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentSetup))
            )
            is MatchRegistrationAction.ShowFinish -> listOf(
                AppAction.MatchList(MatchListAction.ShowFinish(a.match))
            )
            is MatchRegistrationAction.Cancel -> listOf(pop)
            else -> emptyList()
        }
        else -> emptyList()
    }

