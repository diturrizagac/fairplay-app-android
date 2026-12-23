package com.iturrizaga.fairplay.features.matches

import com.iturrizaga.fairplay.core.network.APIClient

suspend fun matchListEffect(state: MatchListState, action: MatchListAction, client: APIClient): List<MatchListAction> =
    when (action) {
        is MatchListAction.OnTask -> if (state.filter in state.loaded || state.filter in state.pending) emptyList() else listOf(MatchListAction.BeginFetch(state.filter))
        is MatchListAction.SetFilter -> if (action.filter in state.loaded || action.filter in state.pending) emptyList() else listOf(MatchListAction.BeginFetch(action.filter))
        is MatchListAction.Refresh -> if (state.filter in state.pending) emptyList() else listOf(MatchListAction.BeginFetch(state.filter))
        is MatchListAction.BeginFetch -> if (state.pending[action.filter] === action) fetch(client, action.filter) else emptyList()
        is MatchListAction.Unregister -> try {
            client.unregisterFromMatch(action.matchId)
            listOfNotNull(runCatching { client.getMatch(action.matchId) }.getOrNull()?.let { MatchListAction.UpdateMatch(it) })
        } catch (e: Exception) {
            listOf(MatchListAction.UnregisterFailure(action.matchId, e.message ?: "Error al cancelar la inscripción."))
        }
        is MatchListAction.CancelMatch -> try {
            listOf(MatchListAction.UpdateMatch(client.cancelMatch(action.matchId)))
        } catch (e: Exception) {
            listOf(MatchListAction.CancelMatchFailure(e.message ?: "Error al cancelar el partido."))
        }
        else -> emptyList()
    }

private suspend fun fetch(client: APIClient, filter: MatchListFilter): List<MatchListAction> = try {
    listOf(MatchListAction.FetchSuccess(client.fetchMatches(filter.name.lowercase()), filter))
} catch (e: Exception) {
    listOf(MatchListAction.FetchFailure(e.message ?: "Error", filter))
}
