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
    val current = state.match ?: return emptyList()
    if (action is MatchRegistrationAction.Unregister) {
        if (!state.isUnregistering || state.unregisterRequestId != action.requestId) return emptyList()
        return try {
            try { client.unregisterFromMatch(current.id) } catch (e: com.iturrizaga.fairplay.core.network.APIError.Conflict) {
                if (e.code != "NOT_REGISTERED") throw e
            }
            val fresh = try { client.getMatch(current.id) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) {
                current.copy(viewer = current.viewer.copy(isRegistered = false))
            }
            listOf(MatchRegistrationAction.UnregisterSuccess(fresh))
        } catch (e: kotlinx.coroutines.CancellationException) { throw e
        } catch (_: Exception) { listOf(MatchRegistrationAction.UnregisterFailure()) }
    }
    if (action !is MatchRegistrationAction.Confirm || !state.isConfirming || state.requestId != action.requestId) return emptyList()
    return try {
        try { client.registerForMatch(current.id) } catch (e: com.iturrizaga.fairplay.core.network.APIError.Conflict) {
            if (e.code != "ALREADY_REGISTERED") throw e
        }
        val fresh = try { client.getMatch(current.id) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) {
            current.copy(viewer = current.viewer.copy(isRegistered = true))
        }
        listOf(MatchRegistrationAction.ConfirmSuccess(fresh))
    } catch (e: kotlinx.coroutines.CancellationException) { throw e
    } catch (e: Exception) {
        listOf(MatchRegistrationAction.ConfirmFailure((e as? com.iturrizaga.fairplay.core.network.APIError.Conflict)?.code ?: "OTHER"))
    }
}
