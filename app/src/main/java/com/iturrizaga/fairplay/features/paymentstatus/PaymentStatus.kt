package com.iturrizaga.fairplay.features.paymentstatus

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.network.APIClient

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
suspend fun paymentStatusEffect(state: PaymentStatusState, action: PaymentStatusAction, client: APIClient): List<PaymentStatusAction> = emptyList()
@Composable fun PaymentStatusScreen(state: PaymentStatusState, onAction: (PaymentStatusAction) -> Unit) { }
