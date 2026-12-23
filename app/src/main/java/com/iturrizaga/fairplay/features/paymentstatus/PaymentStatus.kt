package com.iturrizaga.fairplay.features.paymentstatus

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.store.Effect

sealed class PaymentStatusAction {
    data object Remind : PaymentStatusAction()
    data object Edit : PaymentStatusAction()
    data object Back : PaymentStatusAction()
    data object Reset : PaymentStatusAction()
    data class Load(val match: com.iturrizaga.fairplay.core.models.Match) : PaymentStatusAction()
}
data class PaymentStatusState(val placeholder: Unit = Unit)
fun paymentStatusReducer(state: PaymentStatusState, action: PaymentStatusAction): PaymentStatusState = when (action) {
    PaymentStatusAction.Remind, PaymentStatusAction.Edit, PaymentStatusAction.Back -> state
    PaymentStatusAction.Reset -> PaymentStatusState()
    is PaymentStatusAction.Load -> state
}
val paymentStatusEffect: Effect<PaymentStatusState, PaymentStatusAction> = { _, _ -> emptyList() }
@Composable fun PaymentStatusScreen() { }
