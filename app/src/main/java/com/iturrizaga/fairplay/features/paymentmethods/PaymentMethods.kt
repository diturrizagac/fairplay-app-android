package com.iturrizaga.fairplay.features.paymentmethods

import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.PaymentMethod
import com.iturrizaga.fairplay.core.network.isOffline
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.core.network.APIClient
import kotlinx.coroutines.CancellationException

data class MethodForm(val kind: String, val enabled: Boolean = false,
    val phone: String = "", val name: String = "", val configured: Boolean = false,
    val phoneError: Boolean = false, val nameError: Boolean = false,
    val savedPhone: String = "", val savedName: String = "") {
    constructor(saved: PaymentMethod) : this(saved.kind, saved.enabled, saved.phone, saved.displayName,
        configured = true, savedPhone = saved.phone, savedName = saved.displayName)
    /** Edits hidden by the switch are not sent: they were never validated. */
    val sentPhone get() = if (enabled) phone else savedPhone
    val sentName get() = if (enabled) name.trim() else savedName
    val labelRes get() = if (kind == "yape") R.string.payments_yape else R.string.payments_plin
    val headingRes get() = if (enabled) R.string.payments_active else labelRes
}

sealed class PaymentMethodsAction {
    data object Save : PaymentMethodsAction()
    data object Retry : PaymentMethodsAction()
    data object Back : PaymentMethodsAction()
    data object Reset : PaymentMethodsAction()
    data object OnTask : PaymentMethodsAction()
    data class Change(val form: MethodForm) : PaymentMethodsAction()
    class Load(val id: String = java.util.UUID.randomUUID().toString()) : PaymentMethodsAction()
    data class Loaded(val request: Load, val methods: List<PaymentMethod>) : PaymentMethodsAction()
    data class LoadFailed(val request: Load, val offline: Boolean = false, val conflict: Boolean = false) : PaymentMethodsAction()
    class BeginSave(val forms: List<MethodForm>, val id: String = java.util.UUID.randomUUID().toString()) : PaymentMethodsAction()
    data class Saved(val request: BeginSave, val methods: List<PaymentMethod>) : PaymentMethodsAction()
    data class Failed(val request: BeginSave, val completed: List<PaymentMethod> = emptyList(),
        val remaining: List<MethodForm> = request.forms, val offline: Boolean = false,
        val conflict: Boolean = false) : PaymentMethodsAction()
}

data class PaymentMethodsState(
    val forms: List<MethodForm> = listOf(MethodForm("yape"), MethodForm("plin")),
    val load: PaymentMethodsAction.Load? = null,
    val loaded: Boolean = false,
    val loadFailed: Boolean = false,
    val pending: PaymentMethodsAction.BeginSave? = null,
    val failed: PaymentMethodsAction.BeginSave? = null,
    val saved: PaymentMethodsAction.BeginSave? = null,
    val errorEvent: Long = 0,
    val offline: Boolean = false,
    val conflict: Boolean = false
) {
    val buttonRes get() = if (saving) R.string.payments_saving else R.string.payments_save
    val canSave get() = loaded && pending == null && load == null
    val saving get() = pending != null
}

private val phonePattern = Regex("9[0-9]{8}")

private fun MethodForm.validated() = copy(
    phoneError = enabled && !phone.matches(phonePattern),
    nameError = enabled && name.trim().length !in 1..40
)

private fun List<MethodForm>.updatedFrom(methods: List<PaymentMethod>) = map { form ->
    methods.firstOrNull { it.kind == form.kind }?.let(::MethodForm) ?: form
}

fun paymentMethodsReducer(state: PaymentMethodsState, action: PaymentMethodsAction): PaymentMethodsState = when (action) {
    PaymentMethodsAction.Reset -> PaymentMethodsState()
    PaymentMethodsAction.Back -> if (state.pending == null) PaymentMethodsState() else state
    is PaymentMethodsAction.Change ->
        if (state.pending != null) state
        else state.copy(forms = state.forms.map { if (it.kind == action.form.kind) action.form else it }, failed = null)
    is PaymentMethodsAction.Load ->
        if (state.load != null || state.pending != null) state else state.copy(load = action, loadFailed = false)
    is PaymentMethodsAction.Loaded ->
        if (state.load !== action.request) state
        else state.copy(load = null, loaded = true, forms = state.forms.updatedFrom(action.methods))
    is PaymentMethodsAction.LoadFailed ->
        if (state.load !== action.request) state
        else state.copy(
            load = null,
            loadFailed = true,
            offline = action.offline,
            conflict = action.conflict,
            errorEvent = state.errorEvent + 1
        )
    PaymentMethodsAction.Save ->
        if (!state.canSave) state else state.copy(forms = state.forms.map { it.validated() })
    is PaymentMethodsAction.BeginSave ->
        if (!state.canSave) state else state.copy(pending = action, failed = null, saved = null)
    is PaymentMethodsAction.Saved ->
        if (state.pending !== action.request) state
        else state.copy(pending = null, saved = action.request, forms = state.forms.updatedFrom(action.methods))
    is PaymentMethodsAction.Failed ->
        if (state.pending !== action.request) state
        else state.copy(
            pending = null,
            failed = PaymentMethodsAction.BeginSave(action.remaining),
            forms = state.forms.updatedFrom(action.completed),
            offline = action.offline,
            conflict = action.conflict,
            errorEvent = state.errorEvent + 1
        )
    else -> state
}

suspend fun paymentMethodsEffect(
    state: PaymentMethodsState,
    action: PaymentMethodsAction,
    client: APIClient
): List<PaymentMethodsAction> = when (action) {
    PaymentMethodsAction.OnTask ->
        if (!state.loaded && state.load == null) listOf(PaymentMethodsAction.Load()) else emptyList()
    PaymentMethodsAction.Retry -> when {
        state.pending != null || state.load != null || state.conflict -> emptyList()
        state.failed != null -> listOf(PaymentMethodsAction.BeginSave(state.failed.forms))
        state.loadFailed -> listOf(PaymentMethodsAction.Load())
        else -> emptyList()
    }
    PaymentMethodsAction.Save ->
        if (state.canSave && state.forms.none { it.phoneError || it.nameError }) {
            listOf(PaymentMethodsAction.BeginSave(state.forms.filter { it.enabled || it.configured }))
        } else emptyList()
    is PaymentMethodsAction.Load ->
        if (state.load !== action) emptyList()
        else try {
            listOf(PaymentMethodsAction.Loaded(action, client.getPaymentMethods()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            listOf(PaymentMethodsAction.LoadFailed(action, e.isOffline(), e is APIError.Conflict))
        }
    is PaymentMethodsAction.BeginSave -> if (state.pending !== action) emptyList() else listOf(saveMethods(action, client))
    else -> emptyList()
}

/** Saves one method after another. A failure reports what was saved, so a retry sends only the rest. */
private suspend fun saveMethods(request: PaymentMethodsAction.BeginSave, client: APIClient): PaymentMethodsAction {
    val completed = mutableListOf<PaymentMethod>()
    request.forms.forEachIndexed { index, form ->
        try {
            completed += client.putPaymentMethod(form.kind, form.sentPhone, form.sentName, form.enabled)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return PaymentMethodsAction.Failed(
                request, completed, request.forms.drop(index), e.isOffline(), e is APIError.Conflict
            )
        }
    }
    return PaymentMethodsAction.Saved(request, completed)
}
