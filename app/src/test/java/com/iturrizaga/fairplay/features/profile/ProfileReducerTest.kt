package com.iturrizaga.fairplay.features.profile

import org.junit.Assert.*
import org.junit.Test

class ProfileReducerTest {
    @Test fun `32-1 32-2 32-3 failure closes the dialog and forgets the password`() {
        val open = profileReducer(ProfileState(), ProfileAction.ShowDeleteAccount)
        val typed = profileReducer(open, ProfileAction.DeleteAccountPasswordChanged("secret"))
        val request = ProfileAction.BeginDelete("secret")
        val busy = profileReducer(typed, request)
        assertFalse(busy.deleteAccount!!.canSubmit)
        assertEquals(busy, profileReducer(busy, ProfileAction.BeginDelete("secret")))
        assertEquals(busy, profileReducer(busy, ProfileAction.DismissDeleteAccount))
        val failed = profileReducer(busy, ProfileAction.DeleteAccountFailed(request, DeleteAccountError.GENERIC))
        assertNull(failed.deleteAccount)
        assertEquals(ProfileState(deleteFailed = true), failed)
        val wrong = profileReducer(busy, ProfileAction.DeleteAccountFailed(request, DeleteAccountError.INVALID_PASSWORD))
        assertEquals(DeleteAccountError.INVALID_PASSWORD, wrong.deleteAccount?.error)
        assertTrue(wrong.deleteAccount!!.canSubmit && !wrong.deleteFailed)
    }

    @Test fun `32-2 ignores results after session reset`() {
        val request = ProfileAction.BeginDelete("secret")
        val reset = profileReducer(profileReducer(ProfileState(), request), ProfileAction.Reset)
        assertEquals(reset, profileReducer(reset, ProfileAction.DeleteAccountSucceeded(request)))
        assertEquals(reset, profileReducer(reset, ProfileAction.DeleteAccountFailed(request, DeleteAccountError.GENERIC)))
    }

    @Test fun `29-1 30-1 payments visibility and language selection`() {
        val user = com.iturrizaga.fairplay.features.auth.AuthUser("u", "a@example.com", "Alex", true, "p")
        val player = com.iturrizaga.fairplay.support.makePlayer()
        val spanish = com.iturrizaga.fairplay.core.localization.Language.SPANISH
        assertFalse(profilePresentation(user, player, spanish, false).showPayments)
        val shown = profilePresentation(user, player, spanish, true)
        assertTrue(shown.showPayments)
        assertTrue(shown.canEdit)
        assertEquals(spanish, shown.selectedLanguage)
        assertEquals(2, shown.languages.size)
        assertFalse(profilePresentation(user.copy(isAdmin = false), player, spanish, true).showPayments)
    }

    @Test fun `29-2 saved event changes for identical messages`() {
        val once = profileReducer(ProfileState(), ProfileAction.ChangesSaved)
        val twice = profileReducer(once, ProfileAction.ChangesSaved)
        assertEquals(once.savedEvent + 1, twice.savedEvent)
    }
}
