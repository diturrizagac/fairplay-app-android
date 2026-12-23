package com.iturrizaga.fairplay.features.matches

fun matchListReducer(state: MatchListState, action: MatchListAction): MatchListState = when (action) {
    is MatchListAction.Reset             -> MatchListState()
    is MatchListAction.OnTask, is MatchListAction.Refresh -> state
    is MatchListAction.BeginFetch -> if (action.filter in state.pending) state else state.copy(
        pending = state.pending + (action.filter to action), errors = state.errors - action.filter, isLoading = true
    )
    is MatchListAction.FetchSuccess -> {
        val incomingIds = action.matches.map { it.id }.toSet()
        val retained = state.matches.filterNot { it.id in incomingIds || if (action.filter == MatchListFilter.UPCOMING) it.isUpcoming else it.status == com.iturrizaga.fairplay.core.models.MatchStatus.FINISHED }
        state.copy(matches = retained + action.matches, loaded = state.loaded + action.filter,
            pending = state.pending - action.filter, errors = state.errors - action.filter,
            isLoading = (state.pending - action.filter).isNotEmpty(), error = null).syncingRegistrations(action.matches)
    }
    is MatchListAction.FetchFailure -> state.copy(pending = state.pending - action.filter,
        errors = state.errors + (action.filter to action.error), isLoading = (state.pending - action.filter).isNotEmpty())
    is MatchListAction.MarkRegistered    -> state.copy(registeredMatchIds = state.registeredMatchIds + action.matchId)
    is MatchListAction.Unregister        -> state.copy(registeredMatchIds = state.registeredMatchIds - action.matchId)
    is MatchListAction.UnregisterFailure ->
        state.copy(registeredMatchIds = state.registeredMatchIds + action.matchId, error = action.error)
    is MatchListAction.CancelMatchFailure -> state.copy(error = action.error)
    is MatchListAction.AddMatch          -> state.copy(matches = state.matches + action.match)
    is MatchListAction.UpdateMatch       -> {
        val exists = state.matches.any { it.id == action.match.id }
        val matches = if (exists) state.matches.map { if (it.id == action.match.id) action.match else it }
                      else state.matches + action.match
        state.copy(matches = matches).syncingRegistrations(listOf(action.match))
    }
    is MatchListAction.SetFilter         -> state.copy(filter = action.filter)
    is MatchListAction.SetCurrentUser    ->
        if (state.currentUserId == action.userId) state.copy(isAdmin = action.isAdmin)
        else state.copy(currentUserId = action.userId, isAdmin = action.isAdmin, registeredMatchIds = emptySet())
            .syncingRegistrations(state.matches)
    is MatchListAction.CancelMatch,
    is MatchListAction.ShowRegistration,
    is MatchListAction.ShowCreation,
    is MatchListAction.ShowArrangement,
    is MatchListAction.ShowFinish        -> state
}
