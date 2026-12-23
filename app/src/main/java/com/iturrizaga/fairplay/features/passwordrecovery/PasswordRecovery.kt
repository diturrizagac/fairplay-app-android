package com.iturrizaga.fairplay.features.passwordrecovery

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.network.APIClient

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
suspend fun passwordRecoveryEffect(state: PasswordRecoveryState, action: PasswordRecoveryAction, client: APIClient): List<PasswordRecoveryAction> = emptyList()
@Composable fun PasswordRecoveryScreen(state: PasswordRecoveryState, onAction: (PasswordRecoveryAction) -> Unit) { }
