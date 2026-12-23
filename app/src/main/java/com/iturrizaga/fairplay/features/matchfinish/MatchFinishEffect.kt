package com.iturrizaga.fairplay.features.matchfinish

import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import kotlinx.coroutines.CancellationException

suspend fun matchFinishEffect(state: MatchFinishState, action: MatchFinishAction, client: APIClient): List<MatchFinishAction> {
    val id = when (action) { is MatchFinishAction.Submit -> action.requestId; is MatchFinishAction.Retry -> action.requestId; else -> return emptyList() }
    if (!state.isSubmitting || state.requestId != id) return emptyList()
    val match = state.match ?: return emptyList()
    val teams = state.submittedTeams ?: return emptyList()
    return try { listOf(MatchFinishAction.SubmitSuccess(id, client.finishMatch(match.id, teams))) }
    catch (e: CancellationException) { throw e }
    catch (e: Exception) { listOf(MatchFinishAction.SubmitFailure(id, when { e is APIError.Conflict && e.code == "INVALID_MATCH_STATE" -> "CONFLICT"; e is APIError.NetworkFailure || e is java.io.IOException -> "OFFLINE"; else -> "FAILED" })) }
}
