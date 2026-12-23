package com.iturrizaga.fairplay.features.pay

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.network.APIClient

sealed class PayAction {
    data object OpenWallet : PayAction()
    data object ReportPaid : PayAction()
    data object Back : PayAction()
    data object Reset : PayAction()
    data class Load(val match: com.iturrizaga.fairplay.core.models.Match) : PayAction()
}
data class PayState(val placeholder: Unit = Unit)
fun payReducer(state: PayState, action: PayAction): PayState = when (action) {
    PayAction.OpenWallet, PayAction.ReportPaid, PayAction.Back -> state
    PayAction.Reset -> PayState()
    is PayAction.Load -> state
}
suspend fun payEffect(state: PayState, action: PayAction, client: APIClient): List<PayAction> = emptyList()
@Composable fun PayScreen(state: PayState, onAction: (PayAction) -> Unit) { }
