package com.iturrizaga.fairplay.features.paymentmethods

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.store.Effect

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
val paymentMethodsEffect: Effect<PaymentMethodsState, PaymentMethodsAction> = { _, _ -> emptyList() }
@Composable fun PaymentMethodsScreen() { }
