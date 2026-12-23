package com.iturrizaga.fairplay.features.matchregistration

import com.iturrizaga.fairplay.core.network.APIClient

suspend fun matchRegistrationEffect(state: MatchRegistrationState, action: MatchRegistrationAction, client: APIClient): List<MatchRegistrationAction> {
    val loadId = when (action) {
        is MatchRegistrationAction.Show -> action.requestId
        is MatchRegistrationAction.Reload -> action.requestId
        else -> null
    }
    if (loadId != null) {
        if (!state.isLoading || state.loadRequestId != loadId) return emptyList()
        val match = state.match ?: return emptyList()
        return try {
            listOf(MatchRegistrationAction.LoadSuccess(loadId, client.getMatch(match.id)))
        } catch (e: kotlinx.coroutines.CancellationException) { throw e
        } catch (e: Exception) {
            listOf(MatchRegistrationAction.LoadFailure(loadId, e is com.iturrizaga.fairplay.core.network.APIError.NotFound))
        }
    }
    if (action !is MatchRegistrationAction.Confirm) return emptyList()
    if (!state.isConfirming || state.requestId != action.requestId) return emptyList()
    val current = state.match ?: return emptyList()
    return try {
        client.registerForMatch(current.id)
        // The registration already succeeded; a failed refresh just keeps the roster we had.
        val fresh = try { client.getMatch(current.id) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { current }
        listOf(MatchRegistrationAction.ConfirmSuccess(fresh))
    } catch (e: kotlinx.coroutines.CancellationException) { throw e
    } catch (e: Exception) {
        listOf(MatchRegistrationAction.ConfirmFailure(e.message ?: "Error al registrarse en el partido."))
    }
}
