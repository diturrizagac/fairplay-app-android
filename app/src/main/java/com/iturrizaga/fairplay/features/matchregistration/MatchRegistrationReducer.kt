package com.iturrizaga.fairplay.features.matchregistration

fun matchRegistrationReducer(state: MatchRegistrationState, action: MatchRegistrationAction): MatchRegistrationState = when (action) {
    is MatchRegistrationAction.SetPayments -> state.copy(payments = action.enabled)
    is MatchRegistrationAction.Reset          -> MatchRegistrationState(payments = state.payments)
    is MatchRegistrationAction.Show           -> MatchRegistrationState(payments = state.payments, match = action.match, isLoading = true, loadRequestId = action.requestId)
    is MatchRegistrationAction.UpdateMatch -> if (state.match?.id == action.match.id) state.copy(match = action.match, isLoading = false, hasLoaded = true, loadFailed = false, loadRequestId = null) else state
    is MatchRegistrationAction.Reload -> if (state.isLoading || state.match == null) state else state.copy(isLoading = true, loadFailed = false, notFound = false, loadRequestId = action.requestId)
    is MatchRegistrationAction.LoadSuccess -> if (state.loadRequestId != action.requestId || state.match?.id != action.match.id) state else state.copy(match = action.match, isLoading = false, hasLoaded = true, loadFailed = false, loadRequestId = null, waitlistErrorJoin = null)
    is MatchRegistrationAction.LoadFailure -> if (state.loadRequestId != action.requestId) state else state.copy(isLoading = false, loadFailed = true, notFound = action.notFound, loadRequestId = null)
    is MatchRegistrationAction.Confirm        -> if (state.isConfirming || state.match == null) state else state.copy(isConfirming = true, error = null, requestId = action.requestId)
    is MatchRegistrationAction.ConfirmSuccess -> state.copy(match = action.match, isConfirming = false, error = null, requestId = null)
    is MatchRegistrationAction.ConfirmFailure -> state.copy(isConfirming = false, error = action.error, errorEventId = action.eventId, requestId = null)
    is MatchRegistrationAction.Unregister -> if (state.isUnregistering || state.match == null) state else state.copy(isUnregistering = true, unregisterRequestId = action.requestId, unregisterError = false)
    is MatchRegistrationAction.UnregisterSuccess -> state.copy(match = action.match, isUnregistering = false, unregisterRequestId = null, unregisterError = false)
    is MatchRegistrationAction.UnregisterFailure -> state.copy(isUnregistering = false, unregisterRequestId = null, unregisterError = true, unregisterErrorEventId = action.eventId)
    is MatchRegistrationAction.FinishClosed -> state.copy(finishClosedEventId = action.eventId)
    is MatchRegistrationAction.WaitlistRequest -> if (state.waitlistRequestId != null || state.match == null || state.isLoading) state else state.copy(waitlistRequestId = action.requestId, waitlistJoining = action.join, waitlistErrorJoin = null, error = null)
    is MatchRegistrationAction.WaitlistSuccess -> if (state.waitlistRequestId != action.requestId) state else state.copy(match = action.match, waitlistRequestId = null, waitlistErrorJoin = null)
    is MatchRegistrationAction.WaitlistFailure -> when {
        state.waitlistRequestId != action.requestId -> state
        presentRegistrationError(action.error) in setOf(RegistrationErrorPresentation.CLOSED, RegistrationErrorPresentation.PROFILE) ->
            state.copy(waitlistRequestId = null, error = action.error, errorEventId = action.eventId, waitlistErrorEventId = action.eventId)
        else -> state.copy(waitlistRequestId = null, waitlistErrorJoin = if (action.error in waitlistOutdatedErrors) null else action.join, waitlistErrorEventId = action.eventId)
    }
    is MatchRegistrationAction.OpenProfile -> state
    is MatchRegistrationAction.ShowPay, is MatchRegistrationAction.ShowPaymentSetup, is MatchRegistrationAction.ShowFinish -> state
    is MatchRegistrationAction.Cancel         -> MatchRegistrationState(payments = state.payments)
}
