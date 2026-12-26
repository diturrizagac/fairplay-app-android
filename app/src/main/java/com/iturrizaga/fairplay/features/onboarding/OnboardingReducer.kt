package com.iturrizaga.fairplay.features.onboarding

import java.util.UUID

fun onboardingReducer(state: OnboardingState, action: OnboardingAction): OnboardingState = when (action) {
    is OnboardingAction.DismissAccountCreated -> state.copy(accountCreatedEvent = null)
    is OnboardingAction.Reset -> OnboardingState()
    is OnboardingAction.Setup -> state.copy(
        accountCreatedEvent = action.eventId.takeIf { action.accountCreated },
        pendingUser = action.user,
        pendingToken = action.token,
        position = null,
        secondaryPosition = null,
        birthDate = null,
        isLoading = false,
        error = null,
        requestId = null,
        completedRequestId = null
    )
    is OnboardingAction.SetPosition -> state.copy(position = action.position)
    is OnboardingAction.SetSecondaryPosition -> state.copy(secondaryPosition = action.position)
    is OnboardingAction.SetBirthDate -> state.copy(
        birthDate = action.birthDate,
        error = state.error.takeUnless { it == PROFILE_MINIMUM_AGE }
    )
    is OnboardingAction.Submit -> if (state.canContinue(1)) state.copy(isLoading = true, error = null, requestId = UUID.randomUUID().toString()) else state
    is OnboardingAction.SubmitSuccess ->
        if (action.requestId != null && action.requestId != state.requestId) state
        else state.copy(isLoading = false, requestId = null, completedRequestId = action.requestId)
    is OnboardingAction.SubmitFailure ->
        if (action.requestId != null && action.requestId != state.requestId) state
        else state.copy(
            isLoading = false,
            requestId = null,
            error = action.error.takeUnless {
                it == PROFILE_MINIMUM_AGE && action.birthDate != null && action.birthDate != state.birthDate
            }
        )
}
