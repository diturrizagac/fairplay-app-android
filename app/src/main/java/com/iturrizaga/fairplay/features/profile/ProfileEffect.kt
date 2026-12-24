package com.iturrizaga.fairplay.features.profile

import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import kotlinx.coroutines.CancellationException

suspend fun profileEffect(state: ProfileState, action: ProfileAction, client: APIClient): List<ProfileAction> = when (action) {
    ProfileAction.ConfirmDeleteAccount -> state.deleteAccount?.takeIf { it.canSubmit && state.pendingDelete == null }?.let { listOf(ProfileAction.BeginDelete(it.password)) } ?: emptyList()
    is ProfileAction.BeginDelete -> if (state.pendingDelete !== action) emptyList() else try {
        client.deleteAccount(action.password)
        listOf(ProfileAction.DeleteAccountSucceeded(action))
    } catch (e: CancellationException) { throw e } catch (_: APIError.InvalidPassword) {
        listOf(ProfileAction.DeleteAccountFailed(action, DeleteAccountError.INVALID_PASSWORD))
    } catch (_: Exception) { listOf(ProfileAction.DeleteAccountFailed(action, DeleteAccountError.GENERIC)) }
    else -> emptyList()
}
