package com.iturrizaga.fairplay.features.profile

/** Null while the confirmation dialog is closed. */
data class ProfileState(
    val payments: Boolean = false,
    val savedEvent: Long = 0,
    val shownSavedEvent: Long = 0,
    val deleteAccount: DeleteAccountState? = null,
    val deleteFailed: Boolean = false,
    val pendingDelete: ProfileAction.BeginDelete? = null,
    val completedDelete: ProfileAction.BeginDelete? = null
)

data class DeleteAccountState(
    val password: String = "",
    val isSubmitting: Boolean = false,
    val error: DeleteAccountError? = null
) {
    val canSubmit: Boolean get() = password.isNotBlank() && !isSubmitting
}

/** Presentation maps these to messages; the domain never handles text. */
enum class DeleteAccountError { INVALID_PASSWORD, GENERIC }
