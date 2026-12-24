package com.iturrizaga.fairplay.features.players

import com.iturrizaga.fairplay.core.network.APIClient
import kotlinx.coroutines.CancellationException

suspend fun playerListEffect(state: PlayerListState, action: PlayerListAction, client: APIClient): List<PlayerListAction> =
    when (action) {
        is PlayerListAction.OnTask -> if (state.pending != null || state.error != null) emptyList() else listOf(PlayerListAction.BeginFetch())
        is PlayerListAction.Refresh -> if (state.pending != null) emptyList() else listOf(PlayerListAction.BeginFetch())
        is PlayerListAction.BeginFetch -> if (state.pending === action) fetch(action, client) else emptyList()
        else -> emptyList()
    }

private suspend fun fetch(request: PlayerListAction.BeginFetch, client: APIClient): List<PlayerListAction> = try {
    listOf(PlayerListAction.FetchSuccess(request, client.fetchPlayers()))
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    listOf(PlayerListAction.FetchFailure(request, e.message ?: ""))
}

suspend fun playerDetailEffect(state: PlayerDetailState, action: PlayerDetailAction, client: APIClient): List<PlayerDetailAction> = when (action) {
    is PlayerDetailAction.Load -> listOf(PlayerDetailAction.BeginFetch(action.player.id))
    is PlayerDetailAction.Retry -> if (state.pending == null && state.error && state.player != null) listOf(PlayerDetailAction.BeginFetch(state.player.id)) else emptyList()
    is PlayerDetailAction.BeginFetch -> if (state.pending !== action) emptyList() else try {
        listOf(PlayerDetailAction.FetchSuccess(action, client.getPlayer(action.playerId)))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        listOf(PlayerDetailAction.FetchFailure(action))
    }
    else -> emptyList()
}
