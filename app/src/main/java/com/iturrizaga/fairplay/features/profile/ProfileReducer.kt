package com.iturrizaga.fairplay.features.profile

fun profileReducer(state: ProfileState, action: ProfileAction): ProfileState = when (action) {
    is ProfileAction.SavedMessageShown -> state.copy(shownSavedEvent = state.savedEvent)
    is ProfileAction.ChangesSaved -> state.copy(savedEvent = state.savedEvent + 1)
    is ProfileAction.SetPayments -> state.copy(payments = action.enabled)
    is ProfileAction.Reset -> ProfileState(payments = state.payments)
    is ProfileAction.ShowDeleteAccount -> state.copy(deleteAccount = DeleteAccountState(), deleteFailed = false)
    // Closing the dialog mid-request would hide the outcome, so it stays open until the request ends.
    is ProfileAction.DismissDeleteAccount ->
        if (state.deleteAccount?.isSubmitting == true) state else state.copy(deleteAccount = null)
    is ProfileAction.DeleteAccountPasswordChanged -> state.updateDeleteAccount {
        it.copy(password = action.password, error = null)
    }
    is ProfileAction.ConfirmDeleteAccount -> state
    is ProfileAction.BeginDelete -> if (state.pendingDelete != null) state else state.copy(
        pendingDelete = action,
        deleteAccount = state.deleteAccount?.copy(isSubmitting = true, error = null)
    )
    is ProfileAction.DeleteAccountSucceeded ->
        if (state.pendingDelete !== action.request) state else ProfileState(payments = state.payments, completedDelete = action.request)
    is ProfileAction.DeleteAccountFailed -> when {
        state.pendingDelete !== action.request -> state
        action.error == DeleteAccountError.INVALID_PASSWORD ->
            state.copy(pendingDelete = null, deleteAccount = state.deleteAccount?.copy(isSubmitting = false, error = action.error))
        // The password is not kept: retrying asks for it again.
        else -> state.copy(pendingDelete = null, deleteFailed = true, deleteAccount = null)
    }
}

private fun ProfileState.updateDeleteAccount(transform: (DeleteAccountState) -> DeleteAccountState): ProfileState =
    copy(deleteAccount = deleteAccount?.let(transform))
