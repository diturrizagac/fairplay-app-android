package com.iturrizaga.fairplay.features.passwordrecovery

import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.features.auth.passwordTooLong
import com.iturrizaga.fairplay.features.auth.validAccessEmail
import kotlinx.coroutines.CancellationException

// Request values stay in memory and are deliberately omitted from action/state logs.
enum class RecoveryStep { EMAIL, RESET }
enum class RecoveryRequest { SEND, RESEND, RESET }
enum class RecoveryError { OFFLINE, SERVER, RATE_LIMITED, EMAIL, CODE, PASSWORD }
sealed class PasswordRecoveryAction {
    data object Back : PasswordRecoveryAction()
    data object GoEmail : PasswordRecoveryAction()
    data object Reset : PasswordRecoveryAction()
    data object OnTask : PasswordRecoveryAction()
    class Email(val value: String) : PasswordRecoveryAction()
    class Code(val value: String) : PasswordRecoveryAction()
    class Password(val value: String) : PasswordRecoveryAction()
    class Confirmation(val value: String) : PasswordRecoveryAction()
    data object Submit : PasswordRecoveryAction()
    data object Resend : PasswordRecoveryAction()
    data object Retry : PasswordRecoveryAction()
    class Start(val request: RecoveryRequest, val id: Long, val email: String, val code: String, val password: String) : PasswordRecoveryAction()
    data class Sent(val id: Long, val now: Long) : PasswordRecoveryAction()
    data class Completed(val id: Long) : PasswordRecoveryAction()
    data class Failed(val id: Long, val error: RecoveryError) : PasswordRecoveryAction()
    data class Tick(val now: Long) : PasswordRecoveryAction()
}
data class PasswordRecoveryState(
    val step: RecoveryStep = RecoveryStep.EMAIL,
    val email: String = "", val code: String = "", val password: String = "", val confirmation: String = "",
    val checked: Boolean = false, val error: RecoveryError? = null,
    val loading: Boolean = false, val request: RecoveryRequest? = null, val requestId: Long = 0,
    val retry: PasswordRecoveryAction.Start? = null, val resendAt: Long = 0, val now: Long = 0,
    val completed: Boolean = false
) {
    override fun toString() = "PasswordRecoveryState(step=$step, loading=$loading)"
    val canSubmit get() = !loading && if (step == RecoveryStep.EMAIL) email.isNotEmpty() else code.isNotEmpty() && password.isNotEmpty() && confirmation.isNotEmpty()
    val emailError get() = (checked && !validAccessEmail(email)) || error == RecoveryError.EMAIL
    val codeError get() = (checked && !code.matches(Regex("[0-9]{6}"))) || error == RecoveryError.CODE
    val passwordExceedsBytes get() = passwordTooLong(password)
    val passwordError get() = (checked && (password.length !in 8..128 || passwordTooLong(password))) || error == RecoveryError.PASSWORD
    val confirmationError get() = checked && confirmation != password
    val canResend get() = !loading && now >= resendAt
    val valid get() = if (step == RecoveryStep.EMAIL) validAccessEmail(email) else !codeError && !passwordError && !confirmationError
}
fun passwordRecoveryReducer(state: PasswordRecoveryState, action: PasswordRecoveryAction): PasswordRecoveryState = when (action) {
    PasswordRecoveryAction.Reset -> PasswordRecoveryState(requestId = state.requestId + 1)
    PasswordRecoveryAction.GoEmail -> if (state.step == RecoveryStep.RESET) state.copy(step = RecoveryStep.EMAIL, code = "", password = "", confirmation = "", error = null, checked = false, loading = false, requestId = state.requestId + 1, retry = null) else PasswordRecoveryState(requestId = state.requestId + 1)
    is PasswordRecoveryAction.Email -> state.copy(email = action.value, error = null)
    is PasswordRecoveryAction.Code -> state.copy(code = action.value.filter { it in '0'..'9' }.take(6), error = null)
    is PasswordRecoveryAction.Password -> state.copy(password = action.value, error = null)
    is PasswordRecoveryAction.Confirmation -> state.copy(confirmation = action.value, error = null)
    PasswordRecoveryAction.Submit -> if (!state.loading) state.copy(checked = true) else state
    is PasswordRecoveryAction.Start -> if (!state.loading && action.id == state.requestId + 1) state.copy(loading = true, request = action.request, requestId = action.id, retry = action, error = null) else state
    is PasswordRecoveryAction.Sent -> if (state.loading && action.id == state.requestId) state.copy(loading = false, step = RecoveryStep.RESET, checked = false, error = null, resendAt = action.now + 60_000, now = action.now, retry = null) else state
    is PasswordRecoveryAction.Completed -> if (state.loading && action.id == state.requestId) state.copy(loading = false, completed = true, email = "", code = "", password = "", confirmation = "", retry = null) else state
    is PasswordRecoveryAction.Failed -> if (state.loading && action.id == state.requestId) state.copy(loading = false, error = action.error) else state
    is PasswordRecoveryAction.Tick -> state.copy(now = action.now)
    else -> state
}
suspend fun passwordRecoveryEffect(state: PasswordRecoveryState, action: PasswordRecoveryAction, client: APIClient): List<PasswordRecoveryAction> = when (action) {
    PasswordRecoveryAction.Submit -> if (!state.loading && state.canSubmit && state.valid) listOf(PasswordRecoveryAction.Start(if (state.step == RecoveryStep.EMAIL) RecoveryRequest.SEND else RecoveryRequest.RESET, state.requestId + 1, state.email, state.code, state.password)) else emptyList()
    PasswordRecoveryAction.Resend -> if (state.step == RecoveryStep.RESET && state.canResend) listOf(PasswordRecoveryAction.Start(RecoveryRequest.RESEND, state.requestId + 1, state.email, "", "")) else emptyList()
    PasswordRecoveryAction.Retry -> if (!state.loading) state.retry?.let { listOf(PasswordRecoveryAction.Start(it.request, state.requestId + 1, it.email, it.code, it.password)) } ?: emptyList() else emptyList()
    is PasswordRecoveryAction.Start -> if (!state.loading || state.requestId != action.id || state.retry !== action) emptyList() else try {
        if (action.request == RecoveryRequest.RESET) {
            client.resetPassword(action.email, action.code, action.password)
            listOf(PasswordRecoveryAction.Completed(action.id))
        } else {
            client.forgotPassword(action.email)
            listOf(PasswordRecoveryAction.Sent(action.id, System.currentTimeMillis()))
        }
    } catch (e: CancellationException) { throw e } catch (e: Exception) {
        val error = when {
            e is java.io.IOException || e is APIError.NetworkFailure -> RecoveryError.OFFLINE
            e is APIError.Conflict -> when (e.code) {
                "INVALID_OR_EXPIRED_CODE", "VALIDATION_ERROR" -> RecoveryError.CODE
                "INVALID_EMAIL" -> RecoveryError.EMAIL
                "INVALID_PASSWORD" -> RecoveryError.PASSWORD
                "RATE_LIMITED" -> RecoveryError.RATE_LIMITED
                else -> RecoveryError.SERVER
            }
            else -> RecoveryError.SERVER
        }
        listOf(PasswordRecoveryAction.Failed(action.id, error))
    }
    else -> emptyList()
}
