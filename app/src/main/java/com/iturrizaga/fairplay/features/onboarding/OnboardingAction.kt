package com.iturrizaga.fairplay.features.onboarding

import com.iturrizaga.fairplay.features.auth.AuthUser
import com.iturrizaga.fairplay.core.models.PlayerPosition

sealed class OnboardingAction {
    data object DismissAccountCreated : OnboardingAction()
    data object Reset : OnboardingAction()
    data class Setup(val user: AuthUser, val token: String, val accountCreated: Boolean = false, val eventId: String = java.util.UUID.randomUUID().toString()) : OnboardingAction()
    data class SetPosition(val position: PlayerPosition) : OnboardingAction()
    data class SetSecondaryPosition(val position: PlayerPosition?) : OnboardingAction()
    data class SetBirthDate(val birthDate: Long) : OnboardingAction()
    data object Submit : OnboardingAction()
    data class SubmitSuccess(val playerId: String, val requestId: String? = null) : OnboardingAction()
    data class SubmitFailure(val error: String, val requestId: String? = null, val birthDate: Long? = null) : OnboardingAction()
}
