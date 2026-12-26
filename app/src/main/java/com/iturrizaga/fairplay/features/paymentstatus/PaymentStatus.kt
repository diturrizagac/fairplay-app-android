package com.iturrizaga.fairplay.features.paymentstatus

import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.core.network.*
import com.iturrizaga.fairplay.ui.components.TagTone
import kotlinx.coroutines.CancellationException
import java.util.UUID

sealed class PaymentStatusAction {
    data object Edit : PaymentStatusAction()
    data object Back : PaymentStatusAction()
    data object Reset : PaymentStatusAction()
    data object Retry : PaymentStatusAction()
    data object Refresh : PaymentStatusAction()
    data class Select(val item: PaymentItem?) : PaymentStatusAction()
    data object Confirm : PaymentStatusAction()
    data class Choose(val target: String?) : PaymentStatusAction()
    data class Load(val match: Match) : PaymentStatusAction()
    class Fetch(val matchId: String, val id: String = UUID.randomUUID().toString()) : PaymentStatusAction()
    data class Loaded(val request: Fetch, val status: PaymentStatus) : PaymentStatusAction()
    class Mark(val matchId: String, val playerId: String, val target: String,
        val id: String = UUID.randomUUID().toString()) : PaymentStatusAction()
    data class Marked(val request: Mark, val item: PaymentItem) : PaymentStatusAction()
    data class Failed(val request: PaymentStatusAction, val conflict: Boolean, val offline: Boolean) : PaymentStatusAction()
}

data class PaymentStatusState(
    val match: Match? = null,
    val data: PaymentStatus? = null,
    val loading: PaymentStatusAction.Fetch? = null,
    val marking: PaymentStatusAction.Mark? = null,
    val completed: PaymentStatusAction.Mark? = null,
    val failed: PaymentStatusAction? = null,
    val selected: PaymentItem? = null,
    val target: String? = null,
    val conflict: Boolean = false,
    val offline: Boolean = false,
    val errorEvent: Long = 0
) {
    val canRefresh get() = loading == null && marking == null
    val canRemind get() = failed == null && canRefresh
    val pendingCount get() = data?.items.orEmpty().count { it.status == "pending" && !it.refundPending }
}

data class PaymentRowPresentation(
    val label: Int,
    val tone: TagTone,
    val canConfirm: Boolean,
    val canSetPending: Boolean,
    val pendingLabel: Int,
    val confirmMessage: Int
)

/** The reminder never names a player. It carries the organizer's own number, as the payment sheet does. */
fun presentReminder(
    template: String,
    matchName: String,
    date: String,
    location: String,
    fee: String,
    method: PaymentMethodPublic?
): String {
    val destination = method?.let {
        "${it.kind.replaceFirstChar(Char::uppercase)} ${it.phone.chunked(3).joinToString(" ")}"
    }.orEmpty()
    return String.format(template, matchName, date, location, fee, destination).trim()
}

fun presentPaymentRow(item: PaymentItem): PaymentRowPresentation {
    val (label, tone) = when {
        item.refundPending -> R.string.payments_refund to TagTone.ERROR
        item.status == "confirmed" -> R.string.payments_confirmed to TagTone.AQUA
        item.status == "reported" -> R.string.payments_reported to TagTone.GLASS
        else -> R.string.payments_pending to TagTone.FLOODLIGHT
    }
    return PaymentRowPresentation(
        label = label,
        tone = tone,
        canConfirm = !item.refundPending && item.status != "confirmed",
        canSetPending = item.refundPending || item.status != "pending",
        pendingLabel = if (item.refundPending) R.string.payments_refund_settled else R.string.payments_mark_pending,
        confirmMessage = if (item.refundPending) R.string.payments_refund_confirm else R.string.payments_pending_confirm
    )
}

/** The server's order: pending, reported, confirmed, then refunds; by name inside each group. */
private val serverOrder = compareBy<PaymentItem>(
    { if (it.refundPending) 3 else listOf("pending", "reported").indexOf(it.status).let { i -> if (i < 0) 2 else i } },
    { it.name }
)

/** Replaces only the row. The totals come from the server, with the fetch that follows. */
private fun PaymentStatus.replacing(new: PaymentItem): PaymentStatus {
    // A settled refund comes back as plain `pending`, but that player already left the match.
    val settled = new.status == "pending" && items.any { it.playerId == new.playerId && it.refundPending }
    val updated = items.mapNotNull { if (it.playerId != new.playerId) it else new.takeUnless { settled } }
    return copy(items = updated.sortedWith(serverOrder))
}

fun paymentStatusReducer(state: PaymentStatusState, action: PaymentStatusAction): PaymentStatusState = when (action) {
    PaymentStatusAction.Reset -> PaymentStatusState()
    PaymentStatusAction.Back -> if (state.marking == null) PaymentStatusState() else state
    is PaymentStatusAction.Load ->
        if (state.marking != null && state.match?.id == action.match.id) state else PaymentStatusState(match = action.match)
    is PaymentStatusAction.Select ->
        if (state.marking == null) state.copy(selected = action.item, target = null) else state
    is PaymentStatusAction.Choose -> if (state.marking == null) state.copy(target = action.target) else state
    is PaymentStatusAction.Fetch ->
        if (!state.canRefresh || state.match?.id != action.matchId) state
        else state.copy(loading = action, failed = null, conflict = false)
    is PaymentStatusAction.Loaded ->
        if (state.loading !== action.request) state else state.copy(loading = null, data = action.status)
    is PaymentStatusAction.Mark ->
        if (!state.canRefresh || state.match?.id != action.matchId) state
        else state.copy(
            marking = action, completed = null, failed = null, selected = null, target = null, conflict = false
        )
    is PaymentStatusAction.Marked ->
        if (state.marking !== action.request) state
        else state.copy(marking = null, completed = action.request, data = state.data?.replacing(action.item))
    is PaymentStatusAction.Failed ->
        if (state.loading !== action.request && state.marking !== action.request) state
        else state.copy(
            loading = null,
            marking = null,
            failed = action.request,
            conflict = action.conflict,
            offline = action.offline,
            errorEvent = state.errorEvent + 1
        )
    else -> state
}

suspend fun paymentStatusEffect(
    state: PaymentStatusState,
    action: PaymentStatusAction,
    client: APIClient
): List<PaymentStatusAction> = when (action) {
    is PaymentStatusAction.Load ->
        if (state.marking == null) listOf(PaymentStatusAction.Fetch(action.match.id)) else emptyList()
    PaymentStatusAction.Refresh ->
        if (state.match != null && state.canRefresh) listOf(PaymentStatusAction.Fetch(state.match.id)) else emptyList()
    is PaymentStatusAction.Marked ->
        if (state.completed === action.request && state.canRefresh) {
            listOf(PaymentStatusAction.Fetch(action.request.matchId))
        } else emptyList()
    PaymentStatusAction.Confirm ->
        if (state.canRefresh && state.selected != null && state.match != null && state.target != null) {
            listOf(PaymentStatusAction.Mark(state.match.id, state.selected.playerId, state.target))
        } else emptyList()
    PaymentStatusAction.Retry -> {
        val failed = state.failed
        when {
            !state.canRefresh || state.conflict -> emptyList()
            failed is PaymentStatusAction.Fetch -> listOf(PaymentStatusAction.Fetch(failed.matchId))
            failed is PaymentStatusAction.Mark ->
                listOf(PaymentStatusAction.Mark(failed.matchId, failed.playerId, failed.target))
            else -> emptyList()
        }
    }
    is PaymentStatusAction.Fetch ->
        if (state.loading !== action) emptyList()
        else answer(action) { PaymentStatusAction.Loaded(action, client.getPaymentStatus(action.matchId)) }
    is PaymentStatusAction.Mark ->
        if (state.marking !== action) emptyList()
        else answer(action) {
            PaymentStatusAction.Marked(action, client.setPaymentStatus(action.matchId, action.playerId, action.target))
        }
    else -> emptyList()
}

private suspend fun answer(
    request: PaymentStatusAction,
    call: suspend () -> PaymentStatusAction
): List<PaymentStatusAction> = try {
    listOf(call())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    listOf(PaymentStatusAction.Failed(request, e is APIError.Conflict, e.isOffline()))
}
