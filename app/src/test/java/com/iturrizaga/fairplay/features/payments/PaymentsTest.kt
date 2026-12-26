package com.iturrizaga.fairplay.features.payments

import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.features.paymentmethods.*
import com.iturrizaga.fairplay.features.paymentsetup.*
import com.iturrizaga.fairplay.features.navigation.*
import com.iturrizaga.fairplay.features.appconfig.AppConfigAction
import com.iturrizaga.fairplay.core.app.*
import com.iturrizaga.fairplay.ui.visibleRoute
import com.iturrizaga.fairplay.support.FakeAPIClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PaymentsTest {
    private val valid = MethodForm("yape", true, "987654321", "Diego I.")
    private val method = PaymentMethod("yape", "987654321", "Diego I.", true, "2026-12-08T15:00:00Z")

    @Test fun `34-1 switch off retains data`() {
        val s = PaymentMethodsState(forms = listOf(valid), loaded = true)
        val off = paymentMethodsReducer(s, PaymentMethodsAction.Change(valid.copy(enabled = false)))
        assertEquals(valid.phone, off.forms.single().phone)
        assertEquals(valid.name, off.forms.single().name)
        assertEquals(R.string.payments_yape, off.forms.single().headingRes)
        assertEquals(R.string.payments_active, valid.headingRes)
    }
    @Test fun `34-2 validation shows both errors`() {
        val s = paymentMethodsReducer(PaymentMethodsState(forms = listOf(MethodForm("yape", true)), loaded = true), PaymentMethodsAction.Save)
        assertTrue(s.forms.single().phoneError); assertTrue(s.forms.single().nameError)
    }
    @Test fun `34-3 prevents a second save and ignores late result`() = runBlocking {
        val request = PaymentMethodsAction.BeginSave(listOf(valid))
        val s = paymentMethodsReducer(PaymentMethodsState(forms = listOf(valid), loaded = true), request)
        assertTrue(s.saving); assertFalse(s.canSave); assertEquals(R.string.payments_saving, s.buttonRes)
        assertTrue(paymentMethodsEffect(s, PaymentMethodsAction.Save, FakeAPIClient()).isEmpty())
        val stale = PaymentMethodsAction.BeginSave(listOf(valid))
        assertEquals(s, paymentMethodsReducer(s, PaymentMethodsAction.Saved(stale, listOf(method))))
    }
    @Test fun `34-4 retry keeps values and repeats request`() = runBlocking {
        val request = PaymentMethodsAction.BeginSave(listOf(valid))
        val pending = paymentMethodsReducer(PaymentMethodsState(forms = listOf(valid), loaded = true), request)
        val failed = paymentMethodsReducer(pending, PaymentMethodsAction.Failed(request))
        assertEquals(valid, failed.forms.single())
        val retry = paymentMethodsEffect(failed, PaymentMethodsAction.Retry, FakeAPIClient()).single() as PaymentMethodsAction.BeginSave
        assertEquals(request.forms, retry.forms)
    }
    @Test fun `20-1 and 20-2 selection controls save`() {
        val empty = PaymentSetupState(loaded = true, amount = "140")
        assertFalse(empty.canSave)
        val enabled = empty.copy(methods = listOf(method), selected = setOf("yape"))
        assertTrue(enabled.canSave); assertEquals(14000, enabled.cents)
        assertTrue(presentSetupMethod(method, enabled.selected).selected)
        assertEquals(R.string.payments_selected, presentSetupMethod(method, enabled.selected).selectedLabelRes)
    }
    @Test fun `20-3 blocks duplicate and ignores late answer`() = runBlocking {
        val request = PaymentSetupAction.BeginSave("m1", 14000, listOf("yape"))
        val s = paymentSetupReducer(PaymentSetupState(loaded = true, amount = "140", selected = setOf("yape")), request)
        assertFalse(s.canSave); assertEquals(R.string.payments_saving, s.buttonRes)
        assertTrue(paymentSetupEffect(s, PaymentSetupAction.SaveAndActivate, FakeAPIClient()).isEmpty())
        val stale = PaymentSetupAction.BeginSave("m1", 14000, listOf("yape"))
        val result = PaymentSetup(14000, 1010, "PEN", emptyList(), false)
        assertEquals(s, paymentSetupReducer(s, PaymentSetupAction.Saved(stale, result)))
        assertEquals(result, paymentSetupReducer(s, PaymentSetupAction.Saved(request, result)).result)
    }
    @Test fun `20-4 retry repeats request and conflict is not retried`() = runBlocking {
        val request = PaymentSetupAction.BeginSave("m1", 14000, listOf("yape"))
        val s = paymentSetupReducer(PaymentSetupState(loaded = true, amount = "140", selected = setOf("yape")), request)
        val failed = paymentSetupReducer(s, PaymentSetupAction.Failed(request, false))
        val retry = paymentSetupEffect(failed, PaymentSetupAction.Retry, FakeAPIClient()).single() as PaymentSetupAction.BeginSave
        assertEquals(request.cents, retry.cents); assertEquals(request.methods, retry.methods)
        assertTrue(paymentSetupEffect(failed.copy(conflict = true), PaymentSetupAction.Retry, FakeAPIClient()).isEmpty())
    }
    @Test fun `AC-1 payment routes cannot be opened or restored when disabled`() {
        listOf(AppRoute.PaymentSetup, AppRoute.PaymentMethods, AppRoute.PaymentStatus).forEach { route ->
            assertNull(visibleRoute(route, false))
            assertTrue(appReducer(AppState(), AppAction.Navigation(NavigationAction.Push(route))).navigation.stack.isEmpty())
            assertEquals(route, visibleRoute(route, true))
            val restored = AppState(navigation = NavigationState(stack = listOf(route), pendingPush = route, sheet = AppSheet.Pay))
            val disabled = appReducer(restored, AppAction.AppConfig(AppConfigAction.Loaded(AppConfig(), 0)))
            assertTrue(disabled.navigation.stack.isEmpty()); assertNull(disabled.navigation.pendingPush); assertNull(disabled.navigation.sheet)
        }
    }
    @Test fun `20-3 reopen keeps save and late result cannot affect another match`() {
        val match = com.iturrizaga.fairplay.support.makeMatch()
        val request = PaymentSetupAction.BeginSave(match.id, 14000, listOf("yape"))
        val initial = PaymentSetupState(match = match, amount = "140", loaded = true, selected = setOf("yape"))
        val saving = paymentSetupReducer(initial, request)
        assertSame(request, paymentSetupReducer(saving, PaymentSetupAction.Load(match)).pending)
        val other = paymentSetupReducer(saving, PaymentSetupAction.Load(match.copy(id = "other")))
        assertEquals(other, paymentSetupReducer(other, PaymentSetupAction.Saved(request, PaymentSetup(14000, 1010, "PEN", emptyList(), false))))
    }
    @Test fun `34-4 partial save retries only unsaved methods`() = runBlocking {
        val second = MethodForm("plin", true, "912345678", "Organizer")
        val request = PaymentMethodsAction.BeginSave(listOf(valid, second))
        val state = paymentMethodsReducer(PaymentMethodsState(forms = listOf(valid, second), loaded = true), request)
        val base = FakeAPIClient()
        val client = object : com.iturrizaga.fairplay.core.network.APIClient by base {
            override suspend fun putPaymentMethod(kind: String, phone: String, displayName: String, enabled: Boolean): PaymentMethod {
                if (kind == "plin") throw java.io.IOException()
                return method
            }
        }
        val failure = paymentMethodsEffect(state, request, client).single() as PaymentMethodsAction.Failed
        assertEquals(listOf(second), failure.remaining)
        val failed = paymentMethodsReducer(state, failure)
        val retry = paymentMethodsEffect(failed, PaymentMethodsAction.Retry, client).single() as PaymentMethodsAction.BeginSave
        assertEquals(listOf(second), retry.forms)
    }
    @Test fun `sign out resets all payment features and messages`() {
        val initial = AppState(paymentReportedId = "event", paymentPreviousFeeWarningId = "warning", paymentMethods = PaymentMethodsState(forms = listOf(valid)), paymentSetup = PaymentSetupState(amount = "140"), pay = com.iturrizaga.fairplay.features.pay.PayState(selected = "yape"), paymentStatus = com.iturrizaga.fairplay.features.paymentstatus.PaymentStatusState(errorEvent = 3))
        val logout = AppAction.Auth(com.iturrizaga.fairplay.features.auth.AuthAction.Logout)
        val actions = com.iturrizaga.fairplay.core.app.mediators.sessionMediator(initial, logout)
        val reset = actions.fold(appReducer(initial, logout), ::appReducer)
        assertEquals(PaymentMethodsState(), reset.paymentMethods)
        assertEquals(PaymentSetupState(), reset.paymentSetup)
        assertEquals(com.iturrizaga.fairplay.features.pay.PayState(), reset.pay)
        assertEquals(com.iturrizaga.fairplay.features.paymentstatus.PaymentStatusState(), reset.paymentStatus)
        assertNull(reset.paymentReportedId); assertNull(reset.paymentPreviousFeeWarningId)
    }
    @Test fun `20-3 save opens 22 with server fee`() {
        val match = com.iturrizaga.fairplay.support.makeMatch()
        val request = PaymentSetupAction.BeginSave(match.id, 14000, listOf("yape"))
        val setup = PaymentSetup(14000, 1010, "PEN", emptyList(), false)
        val saving = PaymentSetupState(match = match, amount = "140", selected = setOf("yape"), loaded = true, pending = request)
        val result = PaymentSetupAction.Saved(request, setup)
        val state = AppState(appConfig = com.iturrizaga.fairplay.features.appconfig.AppConfigState(config = AppConfig(FeatureFlags(payments = true))), paymentSetup = paymentSetupReducer(saving, result), navigation = NavigationState(stack = listOf(AppRoute.PaymentSetup)))
        val actions = com.iturrizaga.fairplay.core.app.mediators.paymentsMediator(state, AppAction.PaymentSetup(result))
        val load = actions.filterIsInstance<AppAction.PaymentStatus>().single().action as com.iturrizaga.fairplay.features.paymentstatus.PaymentStatusAction.Load
        assertEquals(1010, load.match.payment!!.feePerPlayerCents)
        assertTrue(actions.contains(AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentStatus))))
    }
    @Test fun `34-3 and 20-3 effects return saved server objects`() = runBlocking {
        val client = FakeAPIClient()
        val methodRequest = PaymentMethodsAction.BeginSave(listOf(valid))
        val methodState = paymentMethodsReducer(PaymentMethodsState(forms = listOf(valid), loaded = true), methodRequest)
        val savedMethod = paymentMethodsEffect(methodState, methodRequest, client).single() as PaymentMethodsAction.Saved
        assertEquals(valid.phone, savedMethod.methods.single().phone)
        val match = com.iturrizaga.fairplay.support.makeMatch()
        val request = PaymentSetupAction.BeginSave(match.id, 14000, listOf("yape"))
        val state = PaymentSetupState(match = match, amount = "140", selected = setOf("yape"), loaded = true, pending = request)
        val result = paymentSetupEffect(state, request, client).single() as PaymentSetupAction.Saved
        assertEquals(1000, result.setup.feePerPlayerCents)
        for (code in listOf("PAYMENT_METHOD_NOT_CONFIGURED", "INVALID_MATCH_STATE")) {
            val failing = object : com.iturrizaga.fairplay.core.network.APIClient by client {
                override suspend fun putPaymentSetup(matchId: String, courtTotalCents: Int, methods: List<String>): PaymentSetup = throw com.iturrizaga.fairplay.core.network.APIError.Conflict("failed", code)
            }
            val failure = paymentSetupEffect(state, request, failing).single() as PaymentSetupAction.Failed
            assertTrue(failure.conflict)
            assertTrue(paymentSetupEffect(paymentSetupReducer(state, failure), PaymentSetupAction.Retry, client).isEmpty())
        }
    }

    @Test fun `methods reload selects enabled methods only when selection is empty`() {
        val plin = method.copy(kind = "plin")
        val request = PaymentSetupAction.LoadMethods()
        val match = com.iturrizaga.fairplay.support.makeMatch()
        val existing = com.iturrizaga.fairplay.core.models.MatchPayment("PEN", 1000, emptyList(), null, null)
        val initial = PaymentSetupState(match = match.copy(payment = existing), loading = request)
        val loaded = paymentSetupReducer(initial, PaymentSetupAction.MethodsLoaded(request, listOf(method, plin)))
        assertEquals(setOf("yape", "plin"), loaded.selected)
        val second = PaymentSetupAction.LoadMethods()
        val reload = loaded.copy(selected = setOf("plin"), loading = second)
        assertEquals(setOf("plin"), paymentSetupReducer(reload, PaymentSetupAction.MethodsLoaded(second, listOf(method, plin))).selected)
    }
    @Test fun `method rejection is not retried and network failures are offline`() = runBlocking {
        val base = FakeAPIClient()
        val request = PaymentMethodsAction.BeginSave(listOf(valid))
        val state = paymentMethodsReducer(PaymentMethodsState(forms = listOf(valid), loaded = true), request)
        for (error in listOf(com.iturrizaga.fairplay.core.network.APIError.Conflict("invalid", "INVALID_PHONE"),
            com.iturrizaga.fairplay.core.network.APIError.NetworkFailure(java.io.IOException()))) {
            val client = object : com.iturrizaga.fairplay.core.network.APIClient by base {
                override suspend fun putPaymentMethod(kind: String, phone: String, displayName: String, enabled: Boolean): PaymentMethod = throw error
            }
            val failed = paymentMethodsEffect(state, request, client).single() as PaymentMethodsAction.Failed
            assertEquals(error is com.iturrizaga.fairplay.core.network.APIError.Conflict, failed.conflict)
            assertEquals(error is com.iturrizaga.fairplay.core.network.APIError.NetworkFailure, failed.offline)
            if (failed.conflict) assertTrue(paymentMethodsEffect(paymentMethodsReducer(state, failed), PaymentMethodsAction.Retry, client).isEmpty())
        }
        val load = PaymentSetupAction.LoadMethods()
        val client = object : com.iturrizaga.fairplay.core.network.APIClient by base {
            override suspend fun getPaymentMethods(): List<PaymentMethod> = throw com.iturrizaga.fairplay.core.network.APIError.NetworkFailure(java.io.IOException())
        }
        val failure = paymentSetupEffect(PaymentSetupState(loading = load), load, client).single() as PaymentSetupAction.MethodsFailed
        assertTrue(failure.offline)
    }

    @Test fun `20-1 only plain amounts with two decimals are accepted`() {
        fun cents(amount: String) = PaymentSetupState(amount = amount).cents
        assertEquals(14000, cents("140"))
        assertEquals(14550, cents("145.50"))
        assertEquals(14550, cents("145,5"))
        assertEquals(1000000, cents("10000"))
        for (amount in listOf("1,400", "1.000", "1,400.50", "140.", ".5", "0", "10001")) {
            assertNull(amount, cents(amount))
            assertTrue(amount, PaymentSetupState(amount = amount).amountError)
        }
        assertFalse(PaymentSetupState().amountError)
    }

    @Test fun `34-1 a method switched off is sent with its saved data`() = runBlocking {
        val form = MethodForm(method).copy(enabled = false, phone = "98", name = "")
        val save = PaymentMethodsAction.BeginSave(listOf(form))
        val state = paymentMethodsReducer(PaymentMethodsState(forms = listOf(form), loaded = true), save)
        val sent = mutableListOf<List<Any>>()
        val client = object : com.iturrizaga.fairplay.core.network.APIClient by FakeAPIClient() {
            override suspend fun putPaymentMethod(
                kind: String, phone: String, displayName: String, enabled: Boolean
            ): PaymentMethod {
                sent += listOf(kind, phone, displayName, enabled)
                return method.copy(enabled = false)
            }
        }
        paymentMethodsEffect(state, save, client)
        assertEquals(listOf(listOf<Any>("yape", "987654321", "Diego I.", false)), sent)
    }

    @Test fun `leaving 34 reloads the methods of 20 below it`() {
        val config = com.iturrizaga.fairplay.features.appconfig.AppConfigState(config = AppConfig(FeatureFlags(payments = true)))
        val stack = listOf(AppRoute.PaymentSetup, AppRoute.PaymentMethods)
        val state = AppState(appConfig = config, navigation = NavigationState(stack = stack))
        val back = AppAction.PaymentMethods(PaymentMethodsAction.Back)
        val actions = com.iturrizaga.fairplay.core.app.mediators.paymentsMediator(state, back)
        assertTrue(actions.any { it is AppAction.PaymentSetup && it.action is PaymentSetupAction.LoadMethods })
    }
}
