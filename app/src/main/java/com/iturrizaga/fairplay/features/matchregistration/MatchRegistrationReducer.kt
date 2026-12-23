package com.iturrizaga.fairplay.features.matchregistration

fun matchRegistrationReducer(state: MatchRegistrationState, action: MatchRegistrationAction): MatchRegistrationState = when (action) {
    is MatchRegistrationAction.SetPayments -> state.copy(payments = action.enabled)
    is MatchRegistrationAction.Reset          -> MatchRegistrationState(payments = state.payments)
    is MatchRegistrationAction.Show           -> state.copy(match = action.match, isConfirming = false, error = null)
    is MatchRegistrationAction.Confirm        -> state.copy(isConfirming = true, error = null)
    is MatchRegistrationAction.ConfirmSuccess -> MatchRegistrationState(payments = state.payments)
    is MatchRegistrationAction.ConfirmFailure -> state.copy(isConfirming = false, error = action.error)
    is MatchRegistrationAction.ShowFinish -> state
    is MatchRegistrationAction.Cancel         -> MatchRegistrationState(payments = state.payments)
}
