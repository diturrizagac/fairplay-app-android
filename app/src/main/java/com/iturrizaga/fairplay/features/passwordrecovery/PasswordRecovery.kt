package com.iturrizaga.fairplay.features.passwordrecovery

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.store.Effect

sealed class PasswordRecoveryAction {
    data object Back : PasswordRecoveryAction()
    data object ShowResetPassword : PasswordRecoveryAction()
    data object Reset : PasswordRecoveryAction()
    data object OnTask : PasswordRecoveryAction()
}
data class PasswordRecoveryState(val placeholder: Unit = Unit)
fun passwordRecoveryReducer(state: PasswordRecoveryState, action: PasswordRecoveryAction): PasswordRecoveryState = when (action) {
    PasswordRecoveryAction.Back, PasswordRecoveryAction.ShowResetPassword -> state
    PasswordRecoveryAction.Reset -> PasswordRecoveryState()
    PasswordRecoveryAction.OnTask -> state
}
val passwordRecoveryEffect: Effect<PasswordRecoveryState, PasswordRecoveryAction> = { _, _ -> emptyList() }
@Composable fun PasswordRecoveryScreen() { }
