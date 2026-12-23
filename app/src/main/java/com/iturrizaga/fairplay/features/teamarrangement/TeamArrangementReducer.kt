package com.iturrizaga.fairplay.features.teamarrangement

fun teamArrangementReducer(state: TeamArrangementState, action: TeamArrangementAction): TeamArrangementState = when (action) {
    is TeamArrangementAction.Reset          -> TeamArrangementState()
    is TeamArrangementAction.Load           -> TeamArrangementState(match = action.match, isOrganizer = action.isOrganizer)
    is TeamArrangementAction.Balance        -> if (state.isBalancing || !state.canBalance) state else state.copy(isBalancing = true, error = null, refreshed = false, balanceRequest = action)
    is TeamArrangementAction.BalanceSuccess -> if (state.balanceRequest !== action.request) state else state.copy(match = action.match, isBalancing = false, balanceRequest = null, refreshed = false)
    is TeamArrangementAction.BalanceConflict -> if (state.balanceRequest !== action.request) state else state.copy(match = action.match, isBalancing = false, balanceRequest = null, refreshed = true, changeErrorEventId = java.util.UUID.randomUUID().toString())
    is TeamArrangementAction.BalanceFailure -> if (state.balanceRequest !== action.request) state else state.copy(isBalancing = false, error = action.error, errorEventId = action.eventId, balanceRequest = null)
    is TeamArrangementAction.SelectPlayer -> if (!state.isOrganizer || state.isBalancing || state.selectedPlayerId != null || state.changeRequest != null || state.match?.status != com.iturrizaga.fairplay.core.models.MatchStatus.READY || state.match.teams.none { t -> t.members.any { it.playerId == action.playerId } }) state else state.copy(selectedPlayerId = action.playerId, selectionRequest = action, swapTeamId = null, confirmingRemove = false, previews = null, changeError = null, failedChange = null, refreshed = false)
    is TeamArrangementAction.DismissPlayer -> if (state.changeRequest != null) state else state.copy(selectedPlayerId = null, selectionRequest = null, swapTeamId = null, confirmingRemove = false, changeError = null, failedChange = null)
    is TeamArrangementAction.PreviewLoaded -> if (state.selectionRequest !== action.request) state else state.copy(previews = action.values)
    is TeamArrangementAction.SelectSwapTeam -> if (state.changeRequest != null) state else state.copy(swapTeamId = action.teamId)
    is TeamArrangementAction.ConfirmRemove -> if (state.changeRequest != null) state else state.copy(confirmingRemove = true)
    is TeamArrangementAction.Change -> if (state.changeRequest != null || state.selectedPlayerId == null) state else state.copy(changeRequest = action, confirmingRemove = false, failedChange = null, changeError = null)
    is TeamArrangementAction.ChangeSuccess -> if (state.changeRequest !== action.request) state else state.copy(match = action.match, selectedPlayerId = null, selectionRequest = null, swapTeamId = null, confirmingRemove = false, changeRequest = null, failedChange = null, changeError = null, refreshed = action.refreshed, changeErrorEventId = java.util.UUID.randomUUID().toString())
    is TeamArrangementAction.ChangeFailure -> if (state.changeRequest !== action.request) state else state.copy(changeRequest = null, confirmingRemove = false, failedChange = state.changeRequest, changeError = action.code ?: "UNKNOWN", changeErrorEventId = action.eventId)
    is TeamArrangementAction.Close          -> TeamArrangementState()
}
