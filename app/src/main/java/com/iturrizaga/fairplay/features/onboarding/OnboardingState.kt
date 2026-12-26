package com.iturrizaga.fairplay.features.onboarding

import com.iturrizaga.fairplay.features.auth.AuthUser
import com.iturrizaga.fairplay.core.models.PlayerPosition

data class OnboardingState(
    val accountCreatedEvent: String? = null,
    val pendingUser: AuthUser? = null,
    val pendingToken: String? = null,
    val position: PlayerPosition? = null,
    val secondaryPosition: PlayerPosition? = null,
    val birthDate: Long? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val requestId: String? = null,
    val completedRequestId: String? = null
)


fun OnboardingState.canContinue(step: Int): Boolean =
    !isLoading && position != null && (step == 0 || birthDate != null)

const val PROFILE_OFFLINE = "offline"
const val PROFILE_SERVER_ERROR = "server"

const val PROFILE_MINIMUM_AGE = "minimum_age"
