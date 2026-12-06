package com.iturrizaga.fairplay.features.profile

import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError

suspend fun profileEffect(state: ProfileState, action: ProfileAction, client: APIClient): List<ProfileAction> {
    if (action !is ProfileAction.ConfirmDeleteAccount) return emptyList()
    // Only a submission the reducer accepted (password present, not already in flight) reaches the API.
    val submission = state.deleteAccount?.takeIf { it.isSubmitting } ?: return emptyList()
    return try {
        client.deleteAccount(submission.password)
        listOf(ProfileAction.DeleteAccountSucceeded)
    } catch (e: APIError.InvalidPassword) {
        listOf(ProfileAction.DeleteAccountFailed(DeleteAccountError.INVALID_PASSWORD))
    } catch (e: Exception) {
        listOf(ProfileAction.DeleteAccountFailed(DeleteAccountError.GENERIC))
    }
}
