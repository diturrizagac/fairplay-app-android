package com.iturrizaga.fairplay.features.editprofile

import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import kotlinx.coroutines.CancellationException

sealed class EditProfileAction {
    data class Open(val player: Player) : EditProfileAction()
    data class SetPosition(val position: PlayerPosition) : EditProfileAction()
    data class SetSecondary(val position: PlayerPosition?) : EditProfileAction()
    data class SetBirthDate(val date: Long) : EditProfileAction()
    data object Save : EditProfileAction()
    data object Retry : EditProfileAction()
    class BeginSave(val position: PlayerPosition, val secondary: PlayerPosition?, val date: Long?) : EditProfileAction()
    data class Saved(val request: BeginSave, val player: Player) : EditProfileAction()
    data class Failed(val request: BeginSave, val birthDateRejected: Boolean = false) : EditProfileAction()
    data object Back : EditProfileAction()
    data object Reset : EditProfileAction()
}

data class EditProfileState(
    val original: Player? = null,
    val position: PlayerPosition? = null,
    val secondary: PlayerPosition? = null,
    val date: Long? = null,
    val pending: EditProfileAction.BeginSave? = null,
    val failed: EditProfileAction.BeginSave? = null,
    val saved: EditProfileAction.BeginSave? = null,
    val birthDateRejected: Boolean = false
) {
    fun isPrimarySelected(value: PlayerPosition) = position == value
    fun isSecondarySelected(value: PlayerPosition?) = secondary == value
    fun canSelectSecondary(value: PlayerPosition) = pending == null && position != value
    val canSave: Boolean get() = original != null && date != null && position != null && pending == null &&
        (position != original.position || secondary != original.secondaryPosition || date != original.birthDate)
}

fun editProfileReducer(state: EditProfileState, action: EditProfileAction): EditProfileState = when (action) {
    is EditProfileAction.Open -> if (state.pending != null) state else EditProfileState(original = action.player, position = action.player.position, secondary = action.player.secondaryPosition, date = action.player.birthDate)
    is EditProfileAction.SetPosition -> if (state.pending != null) state else state.copy(position = action.position, secondary = state.secondary.takeUnless { it == action.position }, failed = null)
    is EditProfileAction.SetSecondary -> if (state.pending != null || action.position == state.position) state else state.copy(secondary = action.position, failed = null)
    is EditProfileAction.SetBirthDate -> if (state.pending != null) state else state.copy(date = action.date, failed = null, birthDateRejected = false)
    is EditProfileAction.BeginSave -> if (state.pending != null) state else state.copy(pending = action, failed = null, birthDateRejected = false)
    is EditProfileAction.Failed -> if (state.pending !== action.request) state else state.copy(pending = null, failed = action.request.takeUnless { action.birthDateRejected },
        birthDateRejected = action.birthDateRejected)
    is EditProfileAction.Saved -> if (state.pending !== action.request) state else state.copy(pending = null, saved = action.request)
    EditProfileAction.Back -> if (state.pending == null) EditProfileState() else state
    EditProfileAction.Reset -> EditProfileState()
    else -> state
}

suspend fun editProfileEffect(state: EditProfileState, action: EditProfileAction, client: APIClient): List<EditProfileAction> = when (action) {
    EditProfileAction.Save -> if (state.canSave) listOf(EditProfileAction.BeginSave(state.position!!, state.secondary, state.date.takeIf { it != state.original?.birthDate })) else emptyList()
    EditProfileAction.Retry -> state.failed?.takeIf { state.pending == null }?.let { listOf(EditProfileAction.BeginSave(it.position, it.secondary, it.date)) } ?: emptyList()
    is EditProfileAction.BeginSave -> if (state.pending !== action) emptyList() else try {
        listOf(EditProfileAction.Saved(action, client.updatePlayerProfile(action.position, action.secondary, action.date)))
    } catch (e: CancellationException) { throw e } catch (e: Exception) {
        val rejected = action.date != null && e is APIError.Conflict &&
            e.status == 422 && e.code == "VALIDATION_ERROR"
        listOf(EditProfileAction.Failed(action, rejected))
    }
    else -> emptyList()
}
