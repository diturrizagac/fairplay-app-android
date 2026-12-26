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
            // Leaving after a partial save also changes what 20 can offer.
            PaymentMethodsAction.Back -> if (state.paymentMethods.pending == null) listOf(pop) + reloadSetupMethods(state) else emptyList()
            is PaymentMethodsAction.Saved ->
                if (state.paymentMethods.saved === a.request && state.navigation.stack.lastOrNull() == AppRoute.PaymentMethods) {
                    listOf(pop, AppAction.PaymentMethods(PaymentMethodsAction.Reset)) + reloadSetupMethods(state)
                } else emptyList()
            else -> emptyList()
        }
        is AppAction.PaymentSetup -> when (val a = action.action) {
            PaymentSetupAction.ShowPaymentMethods -> listOf(AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentMethods)))
            PaymentSetupAction.Back -> if (state.paymentSetup.pending == null) listOf(pop) else emptyList()
            is PaymentSetupAction.Saved -> if (state.paymentSetup.saved === a.request && state.navigation.stack.lastOrNull() == AppRoute.PaymentSetup) {
                val match = state.paymentSetup.match?.takeIf { it.id == a.request.matchId } ?: return emptyList()
                val summary = match.payment?.summary
                val updated = match.copy(
                    payment = MatchPayment(
                        a.setup.currency, a.setup.feePerPlayerCents, a.setup.methods, match.payment?.myStatus,
                        PaymentSummary(
                            a.setup.courtTotalCents, summary?.collectedCents ?: 0, summary?.confirmedCount ?: 0,
                            summary?.reportedCount ?: 0, summary?.registeredCount ?: match.registeredCount
                        )
                    )
                )
                buildList {
                    add(AppAction.MatchRegistration(MatchRegistrationAction.UpdateMatch(updated)))
                    add(AppAction.MatchList(MatchListAction.UpdateMatch(updated)))
                    // On a first setup, only the server knows the organizer's own `my_status`.
                    add(AppAction.MatchRegistration(MatchRegistrationAction.Reload()))
                    add(pop)
                    add(AppAction.PaymentSetup(PaymentSetupAction.Reset))
                    add(AppAction.PaymentStatus(PaymentStatusAction.Load(updated)))
                    if (state.navigation.stack.dropLast(1).lastOrNull() != AppRoute.PaymentStatus) {
                        add(AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentStatus)))
                    }
                    if (a.setup.hasPaymentsAtPreviousFee) add(AppAction.PaymentPreviousFeeWarning())
                }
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
            // The totals on 13 and the organizer's own `my_status` come from the server.
            is PaymentStatusAction.Marked ->
                if (state.paymentStatus.completed === a.request) {
                    listOf(AppAction.MatchRegistration(MatchRegistrationAction.Reload()))
                } else emptyList()
            PaymentStatusAction.Back -> if (state.paymentStatus.marking == null) listOf(pop, AppAction.PaymentStatus(PaymentStatusAction.Reset)) else emptyList()
            PaymentStatusAction.Edit -> state.paymentStatus.match?.let { listOf(AppAction.PaymentSetup(PaymentSetupAction.Load(it)), AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentSetup))) } ?: emptyList()
            else -> emptyList()
        }
        else -> emptyList()
    }
}

private fun reloadSetupMethods(state: AppState): List<AppAction> =
    if (state.navigation.stack.dropLast(1).lastOrNull() != AppRoute.PaymentSetup) emptyList()
    else listOf(AppAction.PaymentSetup(PaymentSetupAction.LoadMethods()))
