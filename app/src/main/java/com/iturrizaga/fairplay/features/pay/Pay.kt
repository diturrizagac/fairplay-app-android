package com.iturrizaga.fairplay.features.pay

import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.core.network.*
import kotlinx.coroutines.CancellationException
import java.util.UUID

fun formatPaymentPhone(phone: String): String = phone.chunked(3).joinToString(" ")

sealed class PayAction {
    data object ReportPaid : PayAction()
    data object Retry : PayAction()
    data object Back : PayAction()
    data object Reset : PayAction()
    data class Select(val kind: String) : PayAction()
    data class Load(val match: Match) : PayAction()
    class Begin(val matchId: String, val id: String = UUID.randomUUID().toString()) : PayAction()
    data class Reported(val request: Begin, val payment: MyPayment) : PayAction()
    data class Failed(val request: Begin, val conflict: Boolean, val offline: Boolean) : PayAction()
}

data class PayState(
    val match: Match? = null,
    val selected: String? = null,
    val pending: PayAction.Begin? = null,
    val failed: PayAction.Begin? = null,
    val completed: PayAction.Begin? = null,
    val conflict: Boolean = false,
    val offline: Boolean = false,
    val errorEvent: Long = 0
) {
    val method get() = match?.payment?.methods?.firstOrNull { it.kind == selected }
    val canReport get() = pending == null && failed == null
    val canOpenWallet get() = pending == null
    val buttonRes get() = if (pending != null) R.string.payments_reporting else R.string.payments_paid
}

fun payReducer(state: PayState, action: PayAction): PayState = when (action) {
    PayAction.Reset -> PayState()
    PayAction.Back -> if (state.pending == null) PayState() else state
    is PayAction.Load ->
        if (state.pending != null && state.match?.id == action.match.id) state
        else PayState(match = action.match, selected = action.match.payment?.methods?.firstOrNull()?.kind)
    is PayAction.Select ->
        if (state.pending == null && state.match?.payment?.methods.orEmpty().any { it.kind == action.kind }) {
            state.copy(selected = action.kind)
        } else state
    is PayAction.Begin ->
        if (state.pending != null || state.match?.id != action.matchId) state
        else state.copy(pending = action, failed = null, conflict = false)
    is PayAction.Reported ->
        if (state.pending !== action.request) state else state.copy(pending = null, completed = action.request)
    is PayAction.Failed ->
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

suspend fun payEffect(state: PayState, action: PayAction, client: APIClient): List<PayAction> = when (action) {
    PayAction.ReportPaid ->
        if (state.canReport && state.match != null) listOf(PayAction.Begin(state.match.id)) else emptyList()
    PayAction.Retry ->
        if (state.pending == null && state.failed != null && !state.conflict) {
            listOf(PayAction.Begin(state.failed.matchId))
        } else emptyList()
    is PayAction.Begin ->
        if (state.pending !== action) emptyList()
        else try {
            listOf(PayAction.Reported(action, client.reportPayment(action.matchId)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            listOf(PayAction.Failed(action, e is APIError.Conflict, e.isOffline()))
        }
    else -> emptyList()
}
