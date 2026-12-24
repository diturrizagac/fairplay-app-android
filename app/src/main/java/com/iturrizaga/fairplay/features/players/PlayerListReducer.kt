package com.iturrizaga.fairplay.features.players

fun playerListReducer(state: PlayerListState, action: PlayerListAction): PlayerListState = when (action) {
    is PlayerListAction.Reset         -> PlayerListState()
    is PlayerListAction.OnTask, is PlayerListAction.Refresh -> state
    is PlayerListAction.BeginFetch -> if (state.pending != null) state else state.copy(pending = action, isLoading = true, error = null)
    is PlayerListAction.SetQuery -> state.copy(query = action.query)
    is PlayerListAction.FetchSuccess -> if (state.pending !== action.request) state else state.copy(players = action.players, loaded = true, pending = null, isLoading = false, error = null)
    is PlayerListAction.FetchFailure -> if (state.pending !== action.request) state else state.copy(error = action.error, pending = null, isLoading = false)
    // Dropping the running fetch keeps its older answer from undoing the save.
    is PlayerListAction.PlayerSaved -> state.copy(
        players = state.players.map { if (it.id == action.player.id) action.player else it }, pending = null, isLoading = false
    )
    is PlayerListAction.ShowDetail -> state
}

fun playerDetailReducer(state: PlayerDetailState, action: PlayerDetailAction): PlayerDetailState = when (action) {
    is PlayerDetailAction.Reset, is PlayerDetailAction.Dismiss -> PlayerDetailState()
    is PlayerDetailAction.Load -> PlayerDetailState(player = action.player, isLoading = true)
    is PlayerDetailAction.Retry -> state
    is PlayerDetailAction.BeginFetch -> if (state.pending != null || state.player?.id != action.playerId) state else state.copy(pending = action, isLoading = true, error = false)
    is PlayerDetailAction.FetchSuccess -> if (state.pending !== action.request) state else state.copy(player = action.player, pending = null, isLoading = false, error = false)
    is PlayerDetailAction.FetchFailure -> if (state.pending !== action.request) state else state.copy(pending = null, isLoading = false, error = true)
}
