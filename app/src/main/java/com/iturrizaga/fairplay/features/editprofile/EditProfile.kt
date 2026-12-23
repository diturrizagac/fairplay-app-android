package com.iturrizaga.fairplay.features.editprofile

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.store.Effect

sealed class EditProfileAction {
    data object Save : EditProfileAction()
    data object Back : EditProfileAction()
    data object Reset : EditProfileAction()
    data object OnTask : EditProfileAction()
}
data class EditProfileState(val placeholder: Unit = Unit)
fun editProfileReducer(state: EditProfileState, action: EditProfileAction): EditProfileState = when (action) {
    EditProfileAction.Save, EditProfileAction.Back -> state
    EditProfileAction.Reset -> EditProfileState()
    EditProfileAction.OnTask -> state
}
val editProfileEffect: Effect<EditProfileState, EditProfileAction> = { _, _ -> emptyList() }
@Composable fun EditProfileScreen() { }
