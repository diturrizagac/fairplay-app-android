package com.iturrizaga.fairplay.features.profile

import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.support.FakeAPIClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileEffectTest {
    private val submitting = ProfileState(
        deleteAccount = DeleteAccountState(password = "secret", isSubmitting = true)
    )

    @Test fun confirm_sendsPasswordAndSucceeds() = runBlocking<Unit> {
        val client = FakeAPIClient()
        val actions = profileEffect(submitting, ProfileAction.ConfirmDeleteAccount, client)
        assertEquals("secret", client.deletedWithPassword)
        assertEquals(listOf(ProfileAction.DeleteAccountSucceeded), actions)
    }

    @Test fun wrongPassword_failsWithInvalidPassword() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { deleteAccountResult = Result.failure(APIError.InvalidPassword()) }
        val actions = profileEffect(submitting, ProfileAction.ConfirmDeleteAccount, client)
        assertEquals(listOf(ProfileAction.DeleteAccountFailed(DeleteAccountError.INVALID_PASSWORD)), actions)
    }

    @Test fun otherErrors_failWithGenericError() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { deleteAccountResult = Result.failure(APIError.ServerError(500)) }
        val actions = profileEffect(submitting, ProfileAction.ConfirmDeleteAccount, client)
        assertEquals(listOf(ProfileAction.DeleteAccountFailed(DeleteAccountError.GENERIC)), actions)
    }

    @Test fun notSubmitting_doesNotCallApi() = runBlocking<Unit> {
        val client = FakeAPIClient()
        val idle = ProfileState(deleteAccount = DeleteAccountState(password = ""))
        val actions = profileEffect(idle, ProfileAction.ConfirmDeleteAccount, client)
        assertTrue(actions.isEmpty())
        assertNull(client.deletedWithPassword)
    }

    @Test fun otherActions_areIgnored() = runBlocking<Unit> {
        val client = FakeAPIClient()
        assertTrue(profileEffect(submitting, ProfileAction.ShowDeleteAccount, client).isEmpty())
        assertNull(client.deletedWithPassword)
    }
}
