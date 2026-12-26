package com.iturrizaga.fairplay.features.editprofile

import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.support.makePlayer
import org.junit.Assert.*
import org.junit.Test
import com.iturrizaga.fairplay.support.FakeAPIClient
import kotlinx.coroutines.runBlocking

class EditProfileTest {
    @Test fun `33-1 33-4 33-5 save state preserves edits and rejects duplicate requests`() {
        val player = makePlayer().copy(birthDate = 946684800000L)
        val initial = editProfileReducer(EditProfileState(), EditProfileAction.Open(player))
        assertFalse(initial.canSave)
        val selected = editProfileReducer(initial, EditProfileAction.SetPosition(PlayerPosition.GOALKEEPER))
        val changed = editProfileReducer(selected, EditProfileAction.SetBirthDate(978307200000L))
        assertTrue(changed.canSave)
        val request = EditProfileAction.BeginSave(changed.position!!, changed.secondary, changed.date!!)
        val pending = editProfileReducer(changed, request)
        assertFalse(pending.canSave)
        assertEquals(pending, editProfileReducer(pending, EditProfileAction.BeginSave(request.position, request.secondary, request.date)))
        val failed = editProfileReducer(pending, EditProfileAction.Failed(request))
        assertEquals(changed.date, failed.date)
        assertSame(request, failed.failed)
        assertTrue(failed.canSave)
    }

    @Test fun `33-4 33-5 retry sends the same values and ignores a second save`() = runBlocking {
        val client = FakeAPIClient().apply { updatePlayerResult = Result.failure(IllegalStateException()) }
        val initial = editProfileReducer(EditProfileState(), EditProfileAction.Open(makePlayer().copy(birthDate = 946684800000L)))
        val changed = editProfileReducer(initial, EditProfileAction.SetPosition(PlayerPosition.GOALKEEPER))
        val request = editProfileEffect(changed, EditProfileAction.Save, client).single() as EditProfileAction.BeginSave
        val busy = editProfileReducer(changed, request)
        assertTrue(editProfileEffect(busy, EditProfileAction.Save, client).isEmpty())
        val failure = editProfileEffect(busy, request, client).single()
        val failed = editProfileReducer(busy, failure)
        val retry = editProfileEffect(failed, EditProfileAction.Retry, client).single() as EditProfileAction.BeginSave
        editProfileEffect(editProfileReducer(failed, retry), retry, client)
        assertEquals(2, client.playerUpdates.size)
        assertEquals(client.playerUpdates[0], client.playerUpdates[1])
    }

    @Test fun `33-1 secondary cannot match primary`() {
        val initial = editProfileReducer(EditProfileState(), EditProfileAction.Open(makePlayer().copy(birthDate = 946684800000L)))
        assertEquals(initial, editProfileReducer(initial, EditProfileAction.SetSecondary(initial.position)))
        assertTrue(initial.isPrimarySelected(initial.position!!))
        assertFalse(initial.canSelectSecondary(initial.position))
        assertTrue(initial.isSecondarySelected(initial.secondary))
    }
    @Test fun `unchanged date is omitted and validation requires a sent date`() = runBlocking {
        val client = FakeAPIClient().apply {
            updatePlayerResult = Result.failure(APIError.Conflict("invalid", "VALIDATION_ERROR", 422))
        }
        val initial = editProfileReducer(
            EditProfileState(),
            EditProfileAction.Open(makePlayer().copy(birthDate = 946684800000L))
        )
        val changed = editProfileReducer(initial, EditProfileAction.SetPosition(PlayerPosition.GOALKEEPER))
        val request = editProfileEffect(changed, EditProfileAction.Save, client).single() as EditProfileAction.BeginSave
        assertNull(request.date)
        val busy = editProfileReducer(changed, request)
        val failure = editProfileEffect(busy, request, client).single() as EditProfileAction.Failed
        assertFalse(failure.birthDateRejected)
        assertNull(client.playerUpdates.single().third)
        val dated = editProfileReducer(changed, EditProfileAction.SetBirthDate(978307200000L))
        val datedRequest = editProfileEffect(dated, EditProfileAction.Save, client).single() as EditProfileAction.BeginSave
        val datedBusy = editProfileReducer(dated, datedRequest)
        val rejected = editProfileEffect(datedBusy, datedRequest, client).single() as EditProfileAction.Failed
        assertTrue(rejected.birthDateRejected)
        val failed = editProfileReducer(datedBusy, rejected)
        assertTrue(failed.birthDateRejected)
        assertNull(failed.failed)
        assertFalse(editProfileReducer(failed, EditProfileAction.SetBirthDate(1L)).birthDateRejected)
        assertEquals(EditProfileState(), editProfileReducer(EditProfileState(), rejected))
    }
}
