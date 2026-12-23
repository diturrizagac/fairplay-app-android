package com.iturrizaga.fairplay.features.profile

fun profileReducer(state: ProfileState, action: ProfileAction): ProfileState = when (action) {
    is ProfileAction.SetPayments -> state.copy(payments = action.enabled)
    is ProfileAction.Reset -> ProfileState(payments = state.payments)
    is ProfileAction.ShowDeleteAccount -> state.copy(deleteAccount = DeleteAccountState())
    // Closing the dialog mid-request would hide the outcome, so it stays open until the request ends.
    is ProfileAction.DismissDeleteAccount ->
        if (state.deleteAccount?.isSubmitting == true) state else state.copy(deleteAccount = null)
    is ProfileAction.DeleteAccountPasswordChanged -> state.updateDeleteAccount {
        it.copy(password = action.password, error = null)
    }
    is ProfileAction.ConfirmDeleteAccount -> state.updateDeleteAccount {
        if (it.canSubmit) it.copy(isSubmitting = true, error = null) else it
    }
    is ProfileAction.DeleteAccountSucceeded -> ProfileState(payments = state.payments)
    is ProfileAction.DeleteAccountFailed -> state.updateDeleteAccount {
        it.copy(isSubmitting = false, error = action.error)
    }
}

private fun ProfileState.updateDeleteAccount(transform: (DeleteAccountState) -> DeleteAccountState): ProfileState =
    copy(deleteAccount = deleteAccount?.let(transform))
