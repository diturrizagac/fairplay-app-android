package com.iturrizaga.fairplay.features.teamarrangement

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

suspend fun teamArrangementEffect(state: TeamArrangementState, action: TeamArrangementAction, client: APIClient): List<TeamArrangementAction> {
    val match = state.match ?: return emptyList()
    if (action is TeamArrangementAction.Balance && state.balanceRequest === action) {
        return try { listOf(TeamArrangementAction.BalanceSuccess(action, client.arrangeTeams(match.id))) }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            val current = if ((e as? APIError.Conflict)?.code == "INVALID_MATCH_STATE") reload(match.id, client) else null
            listOf(if (current != null) TeamArrangementAction.BalanceConflict(action, current) else TeamArrangementAction.BalanceFailure(action, failureCode(e)))
        }
    }
    if (action is TeamArrangementAction.SelectPlayer && state.selectionRequest === action) {
        val presentation = presentPlayerActions(state) ?: return emptyList()
        // Only moves are previewed: a swap preview would be one request per player (spec, open question 2).
        val previews = coroutineScope { presentation.targets.map { target -> async {
            target.id to try { client.previewTeams(match.id, presentation.move(target).assignments).balance.percent }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { null }
        } }.awaitAll().toMap() }
        return listOf(TeamArrangementAction.PreviewLoaded(action, previews))
    }
    val request = when (action) {
        is TeamArrangementAction.Change -> action.takeIf { state.changeRequest === it }
        else -> null
    } ?: return emptyList()
    return try {
        val updated = if (request.removePlayerId != null) client.removePlayer(match.id, request.removePlayerId) else client.updateTeams(match.id, request.assignments)
        listOf(TeamArrangementAction.ChangeSuccess(request, updated))
    } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
        val code = (e as? APIError.Conflict)?.code
        if (code == "INVALID_MATCH_STATE" || code == "INVALID_TEAM_ASSIGNMENT") {
            val current = reload(match.id, client)
            listOf(if (current != null) TeamArrangementAction.ChangeSuccess(request, current, refreshed = true) else TeamArrangementAction.ChangeFailure(request, null))
        } else listOf(TeamArrangementAction.ChangeFailure(request, failureCode(e)))
    }
}

private suspend fun reload(matchId: String, client: APIClient): Match? = try { client.getMatch(matchId) }
catch (e: CancellationException) { throw e }
catch (_: Exception) { null }

private fun failureCode(e: Exception): String = when {
    e is java.io.IOException || e is APIError.NetworkFailure -> "NETWORK"
    else -> (e as? APIError.Conflict)?.code ?: "UNKNOWN"
}
