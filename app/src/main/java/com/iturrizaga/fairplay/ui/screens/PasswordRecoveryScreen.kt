package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.features.passwordrecovery.*
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import kotlinx.coroutines.delay

@Composable
fun PasswordRecoveryScreen(state: PasswordRecoveryState, onAction: (PasswordRecoveryAction) -> Unit) {
    LaunchedEffect(state.step, state.resendAt) {
        while (state.step == RecoveryStep.RESET) {
            onAction(PasswordRecoveryAction.Tick(System.currentTimeMillis()))
            delay(1000)
        }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(horizontal = ConvocadosSpacing.XLarge, vertical = ConvocadosSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
        IconButton(onClick = { onAction(PasswordRecoveryAction.Back) }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
        }
        if (state.error in listOf(RecoveryError.OFFLINE, RecoveryError.SERVER, RecoveryError.RATE_LIMITED)) {
            InlineErrorBanner(
                title = stringResource(if (state.error == RecoveryError.OFFLINE) R.string.recovery_offline else R.string.recovery_failed),
                message = stringResource(if (state.error == RecoveryError.RATE_LIMITED) R.string.recovery_rate_limited else R.string.recovery_try_again),
                onRetry = { onAction(PasswordRecoveryAction.Retry) }
            )
        }
        Text(stringResource(if (state.step == RecoveryStep.EMAIL) R.string.recovery_title else R.string.recovery_reset_title), style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(if (state.step == RecoveryStep.EMAIL) R.string.recovery_intro else R.string.recovery_sent), style = MaterialTheme.typography.bodyMedium, color = Cloud.copy(alpha = 0.78f))
        Spacer(Modifier.height(ConvocadosSpacing.Medium))
        if (state.step == RecoveryStep.EMAIL) {
            GlassTextField(value = state.email, onValueChange = { onAction(PasswordRecoveryAction.Email(it)) },
                label = stringResource(R.string.login_email), leadingIcon = Icons.Outlined.Email, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                error = if (state.emailError) stringResource(R.string.signup_invalid_email) else null)
        } else {
            GlassTextField(value = state.code, onValueChange = { onAction(PasswordRecoveryAction.Code(it)) },
                label = stringResource(R.string.recovery_code), leadingIcon = Icons.Outlined.Lock, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                error = if (state.codeError) stringResource(R.string.recovery_invalid_code) else null)
            GlassTextField(value = state.password, onValueChange = { onAction(PasswordRecoveryAction.Password(it)) },
                label = stringResource(R.string.recovery_new_password), leadingIcon = Icons.Outlined.Lock, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), password = true,
                error = if (state.passwordError) stringResource(if (state.passwordExceedsBytes) R.string.access_password_too_long else R.string.signup_password_min, 8) else null)
            GlassTextField(value = state.confirmation, onValueChange = { onAction(PasswordRecoveryAction.Confirmation(it)) },
                label = stringResource(R.string.signup_repeat_password), leadingIcon = Icons.Outlined.Lock, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), password = true,
                error = if (state.confirmationError) stringResource(R.string.signup_repeat_error) else null)
        }
        PrimaryButton(text = stringResource(if (state.step == RecoveryStep.EMAIL) R.string.recovery_send else R.string.recovery_update),
            onClick = { onAction(PasswordRecoveryAction.Submit) }, modifier = Modifier.fillMaxWidth().padding(top = ConvocadosSpacing.Small),
            enabled = state.canSubmit, loading = state.loading, loadingLabel = stringResource(if (state.step == RecoveryStep.EMAIL || state.request == RecoveryRequest.RESEND) R.string.recovery_loading else R.string.recovery_updating))
        if (state.step == RecoveryStep.RESET) TextButton(onClick = { onAction(PasswordRecoveryAction.Resend) }, enabled = state.canResend, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.recovery_resend), color = if (state.canResend) Aqua else Cloud.copy(alpha = 0.62f))
        }
    }
}
