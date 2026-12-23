package com.iturrizaga.fairplay.features.onboarding

import com.iturrizaga.fairplay.core.network.APIClient
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.CancellationException

private val profileRequestMutex = Mutex()

suspend fun onboardingEffect(state: OnboardingState, action: OnboardingAction, client: APIClient): List<OnboardingAction> {
    if (action !is OnboardingAction.Submit) return emptyList()
    val position = state.position ?: return emptyList()
    val birthDate = state.birthDate ?: return emptyList()
    if (!profileRequestMutex.tryLock()) return emptyList()
    return try {
        val playerId = client.createPlayerProfile(position, state.secondaryPosition, birthDate)
        listOf(OnboardingAction.SubmitSuccess(playerId))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        listOf(OnboardingAction.SubmitFailure(if (e is java.io.IOException || e is com.iturrizaga.fairplay.core.network.APIError.NetworkFailure) PROFILE_OFFLINE else PROFILE_SERVER_ERROR))
    } finally {
        profileRequestMutex.unlock()
    }
}
