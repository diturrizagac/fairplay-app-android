package com.iturrizaga.fairplay.features.payments

import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState
import com.iturrizaga.fairplay.core.app.appReducer
import com.iturrizaga.fairplay.core.app.mediators.paymentsMediator
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.features.appconfig.AppConfigState
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationState
import com.iturrizaga.fairplay.features.matchregistration.matchRegistrationEffect
import com.iturrizaga.fairplay.features.matchregistration.matchRegistrationReducer
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.navigation.AppSheet
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.navigation.NavigationState
import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.features.pay.*
import com.iturrizaga.fairplay.features.paymentstatus.*
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.makeMatch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PaymentFlowTest {
    private val methods = listOf(PaymentMethodPublic("yape", "987654321", "Diego"), PaymentMethodPublic("plin", "987654321", "Diego"))
    private val match = makeMatch().copy(payment = MatchPayment("PEN", 1000, methods, "pending", PaymentSummary(14000, 0, 0, 0, 1)))
    private val pending = PaymentItem("p1", "Player", "pending", null, null, null, false)
    private val reported = pending.copy(status = "reported", amountCents = 1000, reportedAt = "2026-12-08T16:00:00Z")
    private val confirmed = reported.copy(status = "confirmed", confirmedAt = "2026-12-08T17:00:00Z")
    private val status = PaymentStatus("PEN", 14000, 1000, 0, 0, 1, 1, listOf(reported))

    @Test fun `21-1 and 21-2 select configured method`() {
        val state = payReducer(PayState(), PayAction.Load(match))
        assertEquals("987 654 321", formatPaymentPhone(state.method!!.phone))
        assertEquals("yape", state.method?.kind)
        assertEquals("plin", payReducer(state, PayAction.Select("plin")).method?.kind)
        assertEquals(state, payReducer(state, PayAction.Select("other")))
    }
    @Test fun `21-3 duplicate taps and late answers are ignored and retry repeats request`() = runBlocking {
        val request = PayAction.Begin(match.id)
        val state = payReducer(payReducer(PayState(), PayAction.Load(match)), request)
        assertEquals(R.string.payments_reporting, state.buttonRes)
        assertTrue(payEffect(state, PayAction.ReportPaid, FakeAPIClient()).isEmpty())
        assertEquals(state, payReducer(state, PayAction.Reported(PayAction.Begin(match.id), MyPayment("reported", 1000, null, null))))
        val failed = payReducer(state, PayAction.Failed(request, false, true))
        assertEquals(match.id, (payEffect(failed, PayAction.Retry, FakeAPIClient()).single() as PayAction.Begin).matchId)
        assertTrue(payEffect(failed.copy(conflict = true), PayAction.Retry, FakeAPIClient()).isEmpty())
    }
    @Test fun `21-4 report accepts only current response`() {
        val request = PayAction.Begin(match.id)
        val state = payReducer(payReducer(PayState(), PayAction.Load(match)), request)
        assertSame(request, payReducer(state, PayAction.Reported(request, MyPayment("reported", 1000, null, null))).completed)
    }
    @Test fun `22-1 row labels and pending count`() {
        assertEquals(R.string.payments_pending, presentPaymentRow(pending).label)
        assertEquals(R.string.payments_reported, presentPaymentRow(reported).label)
        assertEquals(R.string.payments_confirmed, presentPaymentRow(confirmed).label)
        assertEquals(R.string.payments_refund, presentPaymentRow(reported.copy(refundPending = true)).label)
        assertEquals(1, PaymentStatusState(data = status.copy(items = listOf(pending, pending.copy(refundPending = true), reported))).pendingCount)
    }
    @Test fun `22-2 load and 22-6 retry retain data and ignore stale responses`() = runBlocking {
        val request = PaymentStatusAction.Fetch(match.id)
        val loading = paymentStatusReducer(PaymentStatusState(match = match, data = status), request)
        assertSame(request, loading.loading)
        assertEquals(loading, paymentStatusReducer(loading, PaymentStatusAction.Loaded(PaymentStatusAction.Fetch(match.id), status)))
        val failed = paymentStatusReducer(loading, PaymentStatusAction.Failed(request, false, true))
        assertEquals(status, failed.data)
        val retry = paymentStatusEffect(failed, PaymentStatusAction.Retry, FakeAPIClient()).single() as PaymentStatusAction.Fetch
        assertEquals(match.id, retry.matchId)
        assertNull(paymentStatusReducer(failed, retry).failed)
    }
    @Test fun `22-5 all confirmed hides reminder and marking updates server row`() {
        val initial = PaymentStatusState(match = match, data = status)
        val request = PaymentStatusAction.Mark(match.id, reported.playerId, "confirmed")
        val marking = paymentStatusReducer(initial, request)
        val done = paymentStatusReducer(marking, PaymentStatusAction.Marked(request, confirmed))
        assertEquals(confirmed, done.data?.items?.single())
        assertEquals("the totals wait for the server", status.collectedCents, done.data?.collectedCents)
        assertEquals(0, done.pendingCount)
        assertEquals(done, paymentStatusReducer(done, PaymentStatusAction.Marked(request, pending)))
    }
    @Test fun `22-1 mark retry retains exact target and suppresses duplicate requests`() = runBlocking {
        val request = PaymentStatusAction.Mark(match.id, reported.playerId, "pending")
        val state = paymentStatusReducer(PaymentStatusState(match = match, data = status), request)
        assertEquals(state, paymentStatusReducer(state, PaymentStatusAction.Mark(match.id, reported.playerId, "confirmed")))
        val failed = paymentStatusReducer(state, PaymentStatusAction.Failed(request, false, true))
        val retry = paymentStatusEffect(failed, PaymentStatusAction.Retry, FakeAPIClient()).single() as PaymentStatusAction.Mark
        assertEquals(request.matchId, retry.matchId); assertEquals(request.playerId, retry.playerId); assertEquals(request.target, retry.target)
    }
    @Test fun `22-1 refund settlement removes the returned row`() {
        val refund = reported.copy(refundPending = true)
        val request = PaymentStatusAction.Mark(match.id, refund.playerId, "pending")
        val state = paymentStatusReducer(PaymentStatusState(match = match, data = status.copy(items = listOf(refund))), request)
        val result = paymentStatusReducer(state, PaymentStatusAction.Marked(request, refund.copy(status = "pending")))
        assertTrue(result.data!!.items.isEmpty())
    }
    @Test fun `22-1 settled refund with false flag is removed`() {
        val refund = reported.copy(refundPending = true)
        val request = PaymentStatusAction.Mark(match.id, refund.playerId, "pending")
        val state = paymentStatusReducer(PaymentStatusState(match = match, data = status.copy(items = listOf(refund))), request)
        val done = paymentStatusReducer(state, PaymentStatusAction.Marked(request, refund.copy(status = "pending", refundPending = false)))
        assertTrue(done.data!!.items.isEmpty())
    }
    @Test fun `22-1 reminder contains the method and number without player names`() {
        val text = presentReminder("Reminder: %1\$s · %2\$s · %3\$s. Fee: S/ %4\$s. %5\$s", "Thursday match", "Thursday", "Pitch", "10", methods.first())
        assertFalse(text.contains("Player")); assertTrue(text.contains("Yape 987 654 321"))
        assertTrue(PaymentStatusState(match = match.copy(payment = match.payment!!.copy(methods = null)), data = status.copy(items = listOf(pending))).canRemind)
    }
    @Test fun `21-4 reporting and 22-1 marking effects return server results and conflicts do not retry`() = runBlocking {
        val client = FakeAPIClient()
        val report = PayAction.Begin(match.id)
        val reporting = payReducer(payReducer(PayState(), PayAction.Load(match)), report)
        assertTrue(payEffect(reporting, report, client).single() is PayAction.Reported)
        val mark = PaymentStatusAction.Mark(match.id, reported.playerId, "confirmed")
        val marking = paymentStatusReducer(PaymentStatusState(match = match, data = status), mark)
        assertTrue(paymentStatusEffect(marking, mark, client).single() is PaymentStatusAction.Marked)
        for (code in listOf("NOT_REGISTERED", "PAYMENTS_NOT_CONFIGURED", "INVALID_MATCH_STATE")) {
            val failing = object : APIClient by client {
                override suspend fun reportPayment(matchId: String): MyPayment = throw APIError.Conflict("failed", code)
                override suspend fun setPaymentStatus(matchId: String, playerId: String, status: String): PaymentItem = throw APIError.Conflict("failed", code)
            }
            val reportFailure = payEffect(reporting, report, failing).single() as PayAction.Failed
            assertTrue(reportFailure.conflict)
            assertTrue(payEffect(payReducer(reporting, reportFailure), PayAction.Retry, client).isEmpty())
            val markFailure = paymentStatusEffect(marking, mark, failing).single() as PaymentStatusAction.Failed
            assertTrue(markFailure.conflict)
            assertTrue(paymentStatusEffect(paymentStatusReducer(marking, markFailure), PaymentStatusAction.Retry, client).isEmpty())
        }
    }
    @Test fun `22-2 fetch effect succeeds and failed reload clears on next request`() = runBlocking {
        val request = PaymentStatusAction.Fetch(match.id)
        val state = paymentStatusReducer(PaymentStatusState(match = match), request)
        assertTrue(paymentStatusEffect(state, request, FakeAPIClient()).single() is PaymentStatusAction.Loaded)
        val failed = paymentStatusReducer(state, PaymentStatusAction.Failed(request, false, true))
        assertNull(paymentStatusReducer(failed, PaymentStatusAction.Fetch(match.id)).failed)
    }
    @Test fun `21-3 reopening same match preserves request and another match rejects late result`() {
        val request = PayAction.Begin(match.id)
        val state = payReducer(payReducer(PayState(), PayAction.Load(match)), request)
        assertSame(request, payReducer(state, PayAction.Load(match)).pending)
        val other = payReducer(state, PayAction.Load(match.copy(id = "other")))
        assertEquals(other, payReducer(other, PayAction.Reported(request, MyPayment("reported", 1000, null, null))))
    }
    @Test fun `22-1 mark updates match details through mediator and ignores stale response`() {
        val request = PaymentStatusAction.Mark(match.id, reported.playerId, "confirmed")
        val before = paymentStatusReducer(PaymentStatusState(match = match, data = status), request)
        val action = PaymentStatusAction.Marked(request, confirmed)
        val after = paymentStatusReducer(before, action)
        val config = AppConfigState(config = AppConfig(FeatureFlags(payments = true)))
        val actions = paymentsMediator(AppState(appConfig = config, paymentStatus = after), AppAction.PaymentStatus(action))
        assertTrue(actions.any { it is AppAction.MatchRegistration && it.action is MatchRegistrationAction.Reload })
        assertTrue(paymentsMediator(AppState(appConfig = config, paymentStatus = before), AppAction.PaymentStatus(action)).isEmpty())
    }
    @Test fun `21-4 report invalidates in flight match refresh`() {
        val request = MatchRegistrationAction.Reload()
        val initial = MatchRegistrationState(match = match)
        val loading = matchRegistrationReducer(initial, request)
        val reportedMatch = match.copy(payment = match.payment!!.copy(myStatus = "reported"))
        val updated = matchRegistrationReducer(loading, MatchRegistrationAction.UpdateMatch(reportedMatch))
        val late = matchRegistrationReducer(updated, MatchRegistrationAction.LoadSuccess(request.requestId, match))
        assertEquals("reported", late.match!!.payment!!.myStatus)
    }

    @Test fun `mark reloads match and applies the server own status`() = runBlocking {
        val request = PaymentStatusAction.Mark(match.id, reported.playerId, "confirmed")
        val before = paymentStatusReducer(PaymentStatusState(match = match, data = status), request)
        val marked = PaymentStatusAction.Marked(request, confirmed)
        val after = paymentStatusReducer(before, marked)
        val config = AppConfigState(config = AppConfig(FeatureFlags(payments = true)))
        val actions = paymentsMediator(
            AppState(appConfig = config, paymentStatus = after),
            AppAction.PaymentStatus(marked)
        )
        val reload = actions.filterIsInstance<AppAction.MatchRegistration>()
            .map { it.action }.filterIsInstance<MatchRegistrationAction.Reload>().single()
        val initial = MatchRegistrationState(match = match)
        val loading = matchRegistrationReducer(initial, reload)
        val serverMatch = match.copy(payment = match.payment!!.copy(myStatus = "confirmed"))
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun getMatch(matchId: String) = serverMatch
        }
        val result = matchRegistrationEffect(loading, reload, client).single()
        assertEquals("confirmed", matchRegistrationReducer(loading, result).match?.payment?.myStatus)
    }
    @Test fun `marking ignores confirm and option changes`() = runBlocking {
        val mark = PaymentStatusAction.Mark(match.id, pending.playerId, "confirmed")
        val state = PaymentStatusState(match = match, data = status, marking = mark, selected = pending, target = "confirmed")
        assertTrue(paymentStatusEffect(state, PaymentStatusAction.Confirm, FakeAPIClient()).isEmpty())
        assertEquals(state, paymentStatusReducer(state, PaymentStatusAction.Choose("pending")))
    }

    private val enabled = AppConfigState(config = AppConfig(FeatureFlags(payments = true)))

    @Test fun `AC-8 a mark reloads the totals and a failed reload keeps the row`() = runBlocking {
        val mark = PaymentStatusAction.Mark(match.id, reported.playerId, "confirmed")
        val marking = paymentStatusReducer(PaymentStatusState(match = match, data = status), mark)
        val marked = PaymentStatusAction.Marked(mark, confirmed)
        val done = paymentStatusReducer(marking, marked)
        val fetch = paymentStatusEffect(done, marked, FakeAPIClient()).single() as PaymentStatusAction.Fetch
        val offline = object : APIClient by FakeAPIClient() {
            override suspend fun getPaymentStatus(matchId: String): PaymentStatus = throw java.io.IOException()
        }
        val loading = paymentStatusReducer(done, fetch)
        val failed = paymentStatusReducer(loading, paymentStatusEffect(loading, fetch, offline).single())
        assertTrue(failed.offline)
        assertEquals(confirmed, failed.data?.items?.single())
        val server = status.copy(collectedCents = 3000, confirmedCount = 3, items = listOf(confirmed))
        assertEquals(server, paymentStatusReducer(loading, PaymentStatusAction.Loaded(fetch, server)).data)
    }

    @Test fun `21-4 a report updates 13, closes the sheet and shows its message once`() {
        val request = PayAction.Begin(match.id)
        val result = PayAction.Reported(request, MyPayment("reported", 1000, null, null))
        val pay = payReducer(payReducer(payReducer(PayState(), PayAction.Load(match)), request), result)
        val open = NavigationState(stack = listOf(AppRoute.MatchRegistration), sheet = AppSheet.Pay)
        val state = AppState(appConfig = enabled, pay = pay, navigation = open)
        val after = paymentsMediator(state, AppAction.Pay(result)).fold(state, ::appReducer)
        assertNull(after.navigation.sheet)
        assertNotNull(after.paymentReportedId)
        assertNull(appReducer(after, AppAction.PaymentMessageShown).paymentReportedId)
        assertNull(appReducer(after, AppAction.Navigation(NavigationAction.Pop)).paymentReportedId)
    }

    @Test fun `21-1 a match without methods cannot be paid`() {
        assertTrue(match.payment!!.canPay)
        assertFalse(match.payment!!.copy(methods = emptyList()).canPay)
        assertFalse(match.payment!!.copy(myStatus = "reported").canPay)
    }
}
