package com.iturrizaga.fairplay.features.profile

import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.support.FakeAPIClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ProfileEffectTest {
    @Test fun `32-2 32-3 delete request and retry`() = runBlocking {
        val client = FakeAPIClient().apply { deleteAccountResult = Result.failure(APIError.ServerError(500)) }
        val initial = ProfileState(deleteAccount = DeleteAccountState(password = "secret"))
        val request = profileEffect(initial, ProfileAction.ConfirmDeleteAccount, client).single() as ProfileAction.BeginDelete
        val busy = profileReducer(initial, request)
        assertTrue(profileEffect(busy, ProfileAction.ConfirmDeleteAccount, client).isEmpty())
        val result = profileEffect(busy, request, client).single() as ProfileAction.DeleteAccountFailed
        assertEquals(DeleteAccountError.GENERIC, result.error)
        val failed = profileReducer(busy, result)
        assertTrue(failed.deleteFailed && failed.deleteAccount == null && failed.pendingDelete == null)
        val retry = profileReducer(failed, ProfileAction.ShowDeleteAccount)
        assertEquals(DeleteAccountState(), retry.deleteAccount)
        assertTrue(!retry.deleteFailed)
    }

    @Test fun `32-1 invalid password is reported`() = runBlocking {
        val client = FakeAPIClient().apply { deleteAccountResult = Result.failure(APIError.InvalidPassword()) }
        val request = ProfileAction.BeginDelete("wrong")
        val busy = ProfileState(deleteAccount = DeleteAccountState(password = "wrong", isSubmitting = true), pendingDelete = request)
        assertEquals(listOf(ProfileAction.DeleteAccountFailed(request, DeleteAccountError.INVALID_PASSWORD)), profileEffect(busy, request, client))
    }
}
