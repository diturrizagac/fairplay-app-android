package com.iturrizaga.fairplay.features.onboarding

import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException

/** Requests already sent. By id, so an old request does not block the one of a new session. */
private val sentRequests: MutableSet<String> = ConcurrentHashMap.newKeySet()

suspend fun onboardingEffect(state: OnboardingState, action: OnboardingAction, client: APIClient): List<OnboardingAction> {
    if (action !is OnboardingAction.Submit) return emptyList()
    val position = state.position ?: return emptyList()
    val birthDate = state.birthDate ?: return emptyList()
    val requestId = state.requestId ?: return emptyList()
    if (!sentRequests.add(requestId)) return emptyList()
    return try {
        val playerId = client.createPlayerProfile(position, state.secondaryPosition, birthDate)
        listOf(OnboardingAction.SubmitSuccess(playerId, requestId))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val error = when {
            e is APIError.Conflict && e.status == 422 && e.code == "VALIDATION_ERROR" -> PROFILE_MINIMUM_AGE
            e is IOException || e is APIError.NetworkFailure -> PROFILE_OFFLINE
            else -> PROFILE_SERVER_ERROR
        }
        listOf(OnboardingAction.SubmitFailure(error, requestId, birthDate))
    }
}
