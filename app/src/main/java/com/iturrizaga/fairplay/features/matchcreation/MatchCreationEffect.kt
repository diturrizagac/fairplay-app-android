package com.iturrizaga.fairplay.features.matchcreation

import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import kotlinx.coroutines.CancellationException

suspend fun matchCreationEffect(state: MatchCreationState, action: MatchCreationAction, client: APIClient): List<MatchCreationAction> = when (action) {
    is MatchCreationAction.LoadMatchDates -> if (state.datesRequest !== action) emptyList() else try {
        val dates = client.fetchMatches("upcoming").filter { match ->
            match.viewer.isRegistered || match.registeredPlayers.any { it.userId == action.userId }
        }.map { it.date }
        listOf(MatchCreationAction.MatchDatesLoaded(action, dates))
    } catch (e: CancellationException) { throw e } catch (e: Exception) {
        listOf(MatchCreationAction.MatchDatesLoaded(action, emptyList()))
    }
    is MatchCreationAction.Submit -> if (!state.isSubmitting && !state.invalidName() && !state.invalidLocation() && !state.invalidDate(action.now)) listOf(MatchCreationAction.BeginSubmit(state.request())) else emptyList()
    MatchCreationAction.Retry -> if (!state.isSubmitting && state.error != CreationError.FORBIDDEN) state.lastRequest?.let { listOf(MatchCreationAction.BeginSubmit(it)) } ?: emptyList() else emptyList()
    is MatchCreationAction.BeginSubmit -> if (state.pending !== action) emptyList() else try {
        val r = action.request
        listOf(MatchCreationAction.SubmitSuccess(client.createMatch(r.name, r.date, r.location, r.type, r.teams)))
    } catch (e: CancellationException) { throw e } catch (e: Exception) {
        val error = when {
            e is APIError.NetworkFailure || e is java.io.IOException -> CreationError.OFFLINE
            e is APIError.Conflict && e.code == "NOT_AUTHORIZED" -> CreationError.FORBIDDEN
            else -> CreationError.SERVER
        }
        listOf(MatchCreationAction.SubmitFailure(error))
    }
    else -> emptyList()
}
