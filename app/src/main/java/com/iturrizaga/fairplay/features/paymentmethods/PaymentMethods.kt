package com.iturrizaga.fairplay.features.paymentmethods

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.network.APIClient

sealed class PaymentMethodsAction {
    data object Save : PaymentMethodsAction()
    data object Back : PaymentMethodsAction()
    data object Reset : PaymentMethodsAction()
    data object OnTask : PaymentMethodsAction()
}
data class PaymentMethodsState(val placeholder: Unit = Unit)
fun paymentMethodsReducer(state: PaymentMethodsState, action: PaymentMethodsAction): PaymentMethodsState = when (action) {
    PaymentMethodsAction.Save, PaymentMethodsAction.Back -> state
    PaymentMethodsAction.Reset -> PaymentMethodsState()
    PaymentMethodsAction.OnTask -> state
}
suspend fun paymentMethodsEffect(state: PaymentMethodsState, action: PaymentMethodsAction, client: APIClient): List<PaymentMethodsAction> = emptyList()
@Composable fun PaymentMethodsScreen(state: PaymentMethodsState, onAction: (PaymentMethodsAction) -> Unit) { }
