package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.core.app.*
import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.features.paymentmethods.PaymentMethodsAction
import com.iturrizaga.fairplay.features.paymentsetup.PaymentSetupAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.navigation.*
import com.iturrizaga.fairplay.features.pay.PayAction
import com.iturrizaga.fairplay.features.paymentstatus.PaymentStatusAction

fun paymentsMediator(state: AppState, action: AppAction): List<AppAction> {
    if (!state.appConfig.config.features.payments) return emptyList()
    val pop = AppAction.Navigation(NavigationAction.Pop)
    return when (action) {
        is AppAction.PaymentMethods -> when (val a = action.action) {
            PaymentMethodsAction.Back -> if (state.paymentMethods.pending == null) listOf(pop) else emptyList()
            is PaymentMethodsAction.Saved -> if (state.paymentMethods.saved === a.request && state.navigation.stack.lastOrNull() == AppRoute.PaymentMethods) listOf(pop, AppAction.PaymentMethods(PaymentMethodsAction.Reset)) + if (state.navigation.stack.dropLast(1).lastOrNull() == AppRoute.PaymentSetup) listOf(AppAction.PaymentSetup(PaymentSetupAction.LoadMethods())) else emptyList() else emptyList()
            else -> emptyList()
        }
        is AppAction.PaymentSetup -> when (val a = action.action) {
            PaymentSetupAction.ShowPaymentMethods -> listOf(AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentMethods)))
            PaymentSetupAction.Back -> if (state.paymentSetup.pending == null) listOf(pop) else emptyList()
            is PaymentSetupAction.Saved -> if (state.paymentSetup.saved === a.request && state.navigation.stack.lastOrNull() == AppRoute.PaymentSetup) {
                val match = state.paymentSetup.match?.takeIf { it.id == a.request.matchId } ?: return emptyList()
                val old = match.payment
                val summary = old?.summary
                val updated = match.copy(payment = MatchPayment(a.setup.currency, a.setup.feePerPlayerCents, a.setup.methods, old?.myStatus, PaymentSummary(a.setup.courtTotalCents, summary?.collectedCents ?: 0, summary?.confirmedCount ?: 0, summary?.reportedCount ?: 0, summary?.registeredCount ?: match.registeredCount)))
                listOf(AppAction.MatchRegistration(MatchRegistrationAction.UpdateMatch(updated)), AppAction.MatchList(MatchListAction.UpdateMatch(updated)), pop, AppAction.PaymentSetup(PaymentSetupAction.Reset), AppAction.PaymentStatus(PaymentStatusAction.Load(updated))) + (if (state.navigation.stack.dropLast(1).lastOrNull() == AppRoute.PaymentStatus) emptyList() else listOf(AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentStatus)))) + if (a.setup.hasPaymentsAtPreviousFee) listOf(AppAction.PaymentPreviousFeeWarning()) else emptyList()
            } else emptyList()
            else -> emptyList()
        }
        is AppAction.Pay -> when (val a = action.action) {
            PayAction.Back -> if (state.pay.pending == null) listOf(AppAction.Navigation(NavigationAction.DismissSheet)) else emptyList()
            is PayAction.Reported -> if (state.pay.completed === a.request && state.navigation.sheet == AppSheet.Pay) {
                val match = state.pay.match?.takeIf { it.id == a.request.matchId } ?: return emptyList()
                val updated = match.copy(payment = match.payment?.copy(myStatus = a.payment.status))
                listOf(AppAction.MatchRegistration(MatchRegistrationAction.UpdateMatch(updated)), AppAction.MatchList(MatchListAction.UpdateMatch(updated)), AppAction.Navigation(NavigationAction.DismissSheet), AppAction.PaymentReported(), AppAction.Pay(PayAction.Reset))
            } else emptyList()
            else -> emptyList()
        }
        is AppAction.PaymentStatus -> when (val a = action.action) {
            is PaymentStatusAction.Marked -> {
                val match = state.paymentStatus.match
                if (state.paymentStatus.completed === a.request && match?.id == a.request.matchId) listOf(
                    AppAction.MatchRegistration(MatchRegistrationAction.UpdateMatch(match)),
                    AppAction.MatchList(MatchListAction.UpdateMatch(match)),
                    // The organizer may have marked their own payment, and only the server sends `my_status`.
                    AppAction.MatchRegistration(MatchRegistrationAction.Reload())
                ) else emptyList()
            }
            PaymentStatusAction.Back -> if (state.paymentStatus.marking == null) listOf(pop, AppAction.PaymentStatus(PaymentStatusAction.Reset)) else emptyList()
            PaymentStatusAction.Edit -> state.paymentStatus.match?.let { listOf(AppAction.PaymentSetup(PaymentSetupAction.Load(it)), AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentSetup))) } ?: emptyList()
            else -> emptyList()
        }
        else -> emptyList()
    }
}
