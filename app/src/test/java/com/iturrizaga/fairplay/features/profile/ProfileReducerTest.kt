package com.iturrizaga.fairplay.features.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileReducerTest {
    private val opened = profileReducer(ProfileState(), ProfileAction.ShowDeleteAccount)

    @Test fun showDeleteAccount_opensEmptyDialog() {
        assertEquals(DeleteAccountState(), opened.deleteAccount)
    }

    @Test fun passwordChanged_updatesPasswordAndClearsError() {
        val failed = profileReducer(opened, ProfileAction.DeleteAccountFailed(DeleteAccountError.INVALID_PASSWORD))
        val typed = profileReducer(failed, ProfileAction.DeleteAccountPasswordChanged("secret"))
        assertEquals("secret", typed.deleteAccount?.password)
        assertNull(typed.deleteAccount?.error)
    }

    @Test fun confirm_withBlankPassword_doesNotSubmit() {
        val state = profileReducer(opened, ProfileAction.ConfirmDeleteAccount)
        assertEquals(opened, state)
    }

    @Test fun confirm_withPassword_marksSubmitting() {
        val typed = profileReducer(opened, ProfileAction.DeleteAccountPasswordChanged("secret"))
        val state = profileReducer(typed, ProfileAction.ConfirmDeleteAccount)
        assertEquals(true, state.deleteAccount?.isSubmitting)
        assertEquals(false, state.deleteAccount?.canSubmit)
    }

    @Test fun failed_stopsSubmittingAndShowsError() {
        val submitting = profileReducer(
            profileReducer(opened, ProfileAction.DeleteAccountPasswordChanged("x")),
            ProfileAction.ConfirmDeleteAccount
        )
        val state = profileReducer(submitting, ProfileAction.DeleteAccountFailed(DeleteAccountError.GENERIC))
        assertEquals(DeleteAccountState(password = "x", error = DeleteAccountError.GENERIC), state.deleteAccount)
    }

    @Test fun dismiss_closesDialogWhenIdle() {
        assertNull(profileReducer(opened, ProfileAction.DismissDeleteAccount).deleteAccount)
    }

    @Test fun dismiss_isIgnoredWhileSubmitting() {
        val submitting = profileReducer(
            profileReducer(opened, ProfileAction.DeleteAccountPasswordChanged("x")),
            ProfileAction.ConfirmDeleteAccount
        )
        assertEquals(submitting, profileReducer(submitting, ProfileAction.DismissDeleteAccount))
    }

    @Test fun succeeded_resetsState() {
        assertEquals(ProfileState(), profileReducer(opened, ProfileAction.DeleteAccountSucceeded))
    }
}
