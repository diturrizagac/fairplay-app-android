package com.iturrizaga.fairplay.features.profile

sealed class ProfileAction {
    data class SetPayments(val enabled: Boolean) : ProfileAction()
    data object SavedMessageShown : ProfileAction()
    data object ChangesSaved : ProfileAction()
    data object Reset : ProfileAction()
    data object ShowDeleteAccount : ProfileAction()
    data object DismissDeleteAccount : ProfileAction()
    data class DeleteAccountPasswordChanged(val password: String) : ProfileAction()
    data object ConfirmDeleteAccount : ProfileAction()
    class BeginDelete(val password: String) : ProfileAction()
    data class DeleteAccountSucceeded(val request: BeginDelete) : ProfileAction()
    data class DeleteAccountFailed(val request: BeginDelete, val error: DeleteAccountError) : ProfileAction()
}
