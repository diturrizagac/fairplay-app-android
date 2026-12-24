package com.iturrizaga.fairplay.features.matchcreation

fun matchCreationReducer(state: MatchCreationState, action: MatchCreationAction): MatchCreationState = when (action) {
    is MatchCreationAction.LoadMatchDates -> if (state.datesRequest != null) state else state.copy(datesRequest = action, matchDates = emptyList())
    is MatchCreationAction.MatchDatesLoaded -> if (state.datesRequest !== action.request) state else state.copy(datesRequest = null, matchDates = action.dates)
    MatchCreationAction.Reset -> MatchCreationState()
    is MatchCreationAction.SetName -> if (state.isSubmitting) state else state.copy(name = action.name)
    is MatchCreationAction.SetDate -> if (state.isSubmitting) state else state.copy(date = action.date)
    is MatchCreationAction.SetLocation -> if (state.isSubmitting) state else state.copy(location = action.location)
    is MatchCreationAction.SetMatchType -> if (state.isSubmitting) state else state.copy(matchType = action.matchType)
    is MatchCreationAction.SetNumTeams -> if (!state.isSubmitting && action.numTeams in MatchCreationState.allowedNumTeams) state.copy(numTeams = action.numTeams) else state
    is MatchCreationAction.Submit -> if (state.isSubmitting) state else state.copy(showErrors = true, validationTime = action.now)
    MatchCreationAction.Retry -> state
    is MatchCreationAction.BeginSubmit -> if (state.isSubmitting) state else state.copy(pending = action, lastRequest = action.request, error = null)
    is MatchCreationAction.SubmitSuccess -> MatchCreationState()
    is MatchCreationAction.SubmitFailure -> state.copy(pending = null, error = action.error)
    MatchCreationAction.Cancel -> if (state.isSubmitting) state else MatchCreationState()
}
