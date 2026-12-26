package com.iturrizaga.fairplay.features.paymentsetup

import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.core.network.isOffline
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.ui.components.formatSoles
import kotlinx.coroutines.CancellationException

sealed class PaymentSetupAction {
    data object ShowPaymentMethods : PaymentSetupAction()
    data object SaveAndActivate : PaymentSetupAction()
    data object Retry : PaymentSetupAction()
    data object Back : PaymentSetupAction()
    data object Reset : PaymentSetupAction()
    data class Load(val match: Match) : PaymentSetupAction()
    data class AmountChanged(val value: String) : PaymentSetupAction()
    data class Toggle(val kind: String) : PaymentSetupAction()
    class LoadMethods(val id: String = java.util.UUID.randomUUID().toString()) : PaymentSetupAction()
    data class MethodsLoaded(val request: LoadMethods, val methods: List<PaymentMethod>) : PaymentSetupAction()
    data class MethodsFailed(val request: LoadMethods, val offline: Boolean = false) : PaymentSetupAction()
    class BeginSave(val matchId: String, val cents: Int, val methods: List<String>,
        val id: String = java.util.UUID.randomUUID().toString()) : PaymentSetupAction()
    data class Saved(val request: BeginSave, val setup: PaymentSetup) : PaymentSetupAction()
    data class Failed(val request: BeginSave, val conflict: Boolean, val offline: Boolean = false) : PaymentSetupAction()
}

private val amountPattern = Regex("[0-9]{1,6}([.,][0-9]{1,2})?")

data class PaymentSetupState(
    val match: Match? = null,
    val amount: String = "",
    val methods: List<PaymentMethod> = emptyList(),
    val selected: Set<String> = emptySet(),
    val loading: PaymentSetupAction.LoadMethods? = null,
    val loaded: Boolean = false,
    val loadFailed: Boolean = false,
    val pending: PaymentSetupAction.BeginSave? = null,
    val failed: PaymentSetupAction.BeginSave? = null,
    val conflict: Boolean = false,
    val saved: PaymentSetupAction.BeginSave? = null,
    val result: PaymentSetup? = null,
    val errorEvent: Long = 0,
    val offline: Boolean = false
) {
    val buttonRes get() = if (pending != null) R.string.payments_saving else R.string.payments_activate
    /** Null for "1,400" too: read as a decimal it would be S/ 1.40, not the S/ 1400 that was meant. */
    val cents: Int? get() = amount.takeIf(amountPattern::matches)
        ?.replace(',', '.')?.toBigDecimal()?.movePointRight(2)?.toInt()
        ?.takeIf { it in 100..1000000 }
    val amountError get() = amount.isNotEmpty() && cents == null
    val canSave get() = loaded && loading == null && pending == null && cents != null && selected.isNotEmpty()
}

data class SetupMethodPresentation(
    val labelRes: Int,
    val selected: Boolean,
    val selectedLabelRes: Int = R.string.payments_selected
)

fun presentSetupMethod(method: PaymentMethod, selected: Set<String>) = SetupMethodPresentation(
    labelRes = if (method.kind == "yape") R.string.payments_yape else R.string.payments_plin,
    selected = method.kind in selected
)

fun paymentSetupReducer(state: PaymentSetupState, action: PaymentSetupAction): PaymentSetupState = when (action) {
    PaymentSetupAction.Reset -> PaymentSetupState()
    PaymentSetupAction.Back -> if (state.pending == null) PaymentSetupState() else state
    is PaymentSetupAction.Load ->
        if (state.pending != null && state.match?.id == action.match.id) state
        else PaymentSetupState(
            match = action.match,
            amount = action.match.payment?.summary?.courtTotalCents?.let(::formatSoles).orEmpty(),
            selected = action.match.payment?.methods.orEmpty().map { it.kind }.toSet()
        )
    is PaymentSetupAction.AmountChanged ->
        if (state.pending != null) state
        else state.copy(
            amount = action.value.filter { it.isDigit() || it == '.' || it == ',' }.take(9),
            failed = null,
            conflict = false
        )
    is PaymentSetupAction.Toggle ->
        if (state.pending != null) state
        else state.copy(
            selected = if (action.kind in state.selected) state.selected - action.kind else state.selected + action.kind,
            failed = null,
            conflict = false
        )
    is PaymentSetupAction.LoadMethods ->
        if (state.loading != null || state.pending != null) state
        else state.copy(loading = action, loadFailed = false, failed = null, conflict = false)
    is PaymentSetupAction.MethodsLoaded ->
        if (state.loading !== action.request) state
        else {
            val enabled = action.methods.filter { it.enabled }
            val kinds = enabled.map { it.kind }.toSet()
            state.copy(
                loading = null,
                loaded = true,
                methods = enabled,
                selected = state.selected.intersect(kinds).ifEmpty { kinds }
            )
        }
    is PaymentSetupAction.MethodsFailed ->
        if (state.loading !== action.request) state
        else state.copy(loading = null, loadFailed = true, offline = action.offline, errorEvent = state.errorEvent + 1)
    is PaymentSetupAction.BeginSave ->
        if (!state.canSave) state else state.copy(pending = action, failed = null, conflict = false)
    is PaymentSetupAction.Saved ->
        if (state.pending !== action.request) state
        else state.copy(pending = null, saved = action.request, result = action.setup)
    is PaymentSetupAction.Failed ->
        if (state.pending !== action.request) state
        else state.copy(
            pending = null,
            failed = action.request,
            conflict = action.conflict,
            offline = action.offline,
            errorEvent = state.errorEvent + 1
        )
    else -> state
}

suspend fun paymentSetupEffect(
    state: PaymentSetupState,
    action: PaymentSetupAction,
    client: APIClient
): List<PaymentSetupAction> = when (action) {
    is PaymentSetupAction.Load ->
        if (state.pending == null) listOf(PaymentSetupAction.LoadMethods()) else emptyList()
    PaymentSetupAction.Retry -> when {
        state.loading != null || state.pending != null -> emptyList()
        state.loadFailed -> listOf(PaymentSetupAction.LoadMethods())
        state.failed != null && !state.conflict ->
            listOf(PaymentSetupAction.BeginSave(state.failed.matchId, state.failed.cents, state.failed.methods))
        else -> emptyList()
    }
    PaymentSetupAction.SaveAndActivate -> {
        val cents = state.cents
        if (state.canSave && state.match != null && cents != null) {
            listOf(PaymentSetupAction.BeginSave(state.match.id, cents, state.selected.sorted()))
        } else emptyList()
    }
    is PaymentSetupAction.LoadMethods ->
        if (state.loading !== action) emptyList()
        else try {
            listOf(PaymentSetupAction.MethodsLoaded(action, client.getPaymentMethods()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            listOf(PaymentSetupAction.MethodsFailed(action, e.isOffline()))
        }
    is PaymentSetupAction.BeginSave ->
        if (state.pending !== action) emptyList()
        else try {
            listOf(PaymentSetupAction.Saved(action, client.putPaymentSetup(action.matchId, action.cents, action.methods)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            listOf(PaymentSetupAction.Failed(action, e is APIError.Conflict, e.isOffline()))
        }
    else -> emptyList()
}
