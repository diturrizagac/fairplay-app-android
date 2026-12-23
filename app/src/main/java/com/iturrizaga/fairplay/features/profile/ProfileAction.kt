package com.iturrizaga.fairplay.features.profile

sealed class ProfileAction {
    data class SetPayments(val enabled: Boolean) : ProfileAction()
    data object Reset : ProfileAction()
    data object ShowDeleteAccount : ProfileAction()
    data object DismissDeleteAccount : ProfileAction()
    data class DeleteAccountPasswordChanged(val password: String) : ProfileAction()
    data object ConfirmDeleteAccount : ProfileAction()
    data object DeleteAccountSucceeded : ProfileAction()
    data class DeleteAccountFailed(val error: DeleteAccountError) : ProfileAction()
}
