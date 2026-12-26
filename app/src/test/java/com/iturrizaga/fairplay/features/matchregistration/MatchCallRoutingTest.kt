package com.iturrizaga.fairplay.features.matchregistration

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState
import com.iturrizaga.fairplay.core.app.mediators.matchCallMediator
import com.iturrizaga.fairplay.core.models.MatchPayment
import com.iturrizaga.fairplay.core.models.PaymentMethodPublic
import com.iturrizaga.fairplay.features.navigation.AppSheet
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.support.makeMatch
import org.junit.Assert.*
import org.junit.Test

class MatchCallRoutingTest {
    @Test fun `14-2 payment sheet requires both match payment and flag`() {
        val match = makeMatch()
        val paid = match.copy(payment = MatchPayment("PEN", 1000, listOf(PaymentMethodPublic("yape", "987654321", "Diego")), "pending", null))
        val sheet = AppAction.Navigation(NavigationAction.PresentSheet(AppSheet.Pay))
        fun route(enabled: Boolean, paymentMatch: com.iturrizaga.fairplay.core.models.Match) =
            matchCallMediator(AppState(matchRegistration = MatchRegistrationState(payments = enabled)), AppAction.MatchRegistration(MatchRegistrationAction.ConfirmSuccess(paymentMatch)))
        assertFalse(route(false, paid).contains(sheet))
        assertFalse(route(true, match).contains(sheet))
        assertTrue(route(true, paid).contains(sheet))
    }

    @Test fun `14-3 closed and full matches reload`() {
        for (code in listOf("MATCH_FULL", "INVALID_MATCH_STATE", "MATCH_DATE_IN_PAST")) {
            val actions = matchCallMediator(AppState(), AppAction.MatchRegistration(MatchRegistrationAction.ConfirmFailure(code)))
            assertTrue(actions.any { it is AppAction.MatchRegistration && it.action is MatchRegistrationAction.Reload })
        }
    }

    @Test fun `16-2 dropout refreshes the list and returns`() {
        val actions = matchCallMediator(AppState(), AppAction.MatchRegistration(MatchRegistrationAction.UnregisterSuccess(makeMatch())))
        assertTrue(actions.contains(AppAction.MatchList(MatchListAction.Refresh)))
        assertTrue(actions.contains(AppAction.Navigation(NavigationAction.Pop)))
    }
}
