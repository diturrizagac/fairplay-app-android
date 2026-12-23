package com.iturrizaga.fairplay.features.pay

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.store.Effect

sealed class PayAction {
    data object Reset : PayAction()
    data class Load(val match: com.iturrizaga.fairplay.core.models.Match) : PayAction()
}
data class PayState(val placeholder: Unit = Unit)
fun payReducer(state: PayState, action: PayAction): PayState = when (action) {
    PayAction.Reset -> PayState()
    is PayAction.Load -> state
}
val payEffect: Effect<PayState, PayAction> = { _, _ -> emptyList() }
@Composable fun PayScreen() { }
