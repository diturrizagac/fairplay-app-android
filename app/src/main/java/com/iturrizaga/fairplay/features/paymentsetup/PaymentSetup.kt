package com.iturrizaga.fairplay.features.paymentsetup

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.network.APIClient

sealed class PaymentSetupAction {
    data object ShowPaymentMethods : PaymentSetupAction()
    data object SaveAndActivate : PaymentSetupAction()
    data object Back : PaymentSetupAction()
    data object Reset : PaymentSetupAction()
    data class Load(val match: com.iturrizaga.fairplay.core.models.Match) : PaymentSetupAction()
}
data class PaymentSetupState(val placeholder: Unit = Unit)
fun paymentSetupReducer(state: PaymentSetupState, action: PaymentSetupAction): PaymentSetupState = when (action) {
    PaymentSetupAction.ShowPaymentMethods, PaymentSetupAction.SaveAndActivate, PaymentSetupAction.Back -> state
    PaymentSetupAction.Reset -> PaymentSetupState()
    is PaymentSetupAction.Load -> state
}
suspend fun paymentSetupEffect(state: PaymentSetupState, action: PaymentSetupAction, client: APIClient): List<PaymentSetupAction> = emptyList()
@Composable fun PaymentSetupScreen(state: PaymentSetupState, onAction: (PaymentSetupAction) -> Unit) { }
