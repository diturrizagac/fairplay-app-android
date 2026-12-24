package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.ui.components.ConvocadosBackdrop
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SecondaryGlassButton
import com.iturrizaga.fairplay.ui.components.Wordmark
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.features.auth.AuthError
import com.iturrizaga.fairplay.features.auth.AuthState
import com.iturrizaga.fairplay.features.auth.validAccessEmail
import com.iturrizaga.fairplay.features.auth.canLogin
import com.iturrizaga.fairplay.ui.theme.FairplayTheme

@Composable
fun AuthScreen(
    state: AuthState,
    currentLanguage: Language,
    onLogin: (email: String, password: String) -> Unit,
    onSignupClick: () -> Unit,
    onRecoveryClick: () -> Unit = {},
    onDismissRecoveryMessage: () -> Unit = {},
    onClearError: () -> Unit,
    onLanguageChange: (Language) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    fun edited() { if (state.error != null) onClearError() }
    fun submit() {
        checked = true
        if (validAccessEmail(email)) onLogin(email, password)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(ConvocadosSpacing.XLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
    ) {
        if (state.showRecoveryMessage) {
            com.iturrizaga.fairplay.ui.components.ConfirmationSnackbar(
                message = stringResource(R.string.recovery_success), onDismiss = onDismissRecoveryMessage, eventKey = state.recoveryMessage
            )
        }
        if (state.error != null && state.error != AuthError.INVALID_CREDENTIALS) {
            AccessErrorBanner(state.error, R.string.access_login_failed, R.string.access_offline_login, ::submit)
        }
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(76.dp).graphicsLayer {
                scaleX = 1.9f
                scaleY = 1.9f
            }
        )

        Wordmark(label = stringResource(R.string.auth_title))

        Spacer(Modifier.height(ConvocadosSpacing.Large))

        if (state.isSessionExpired) {
            InlineErrorBanner(
                title = stringResource(R.string.login_session_expired),
                message = stringResource(R.string.login_session_expired_detail)
            )
        }

        Text(
            text = stringResource(R.string.login_heading),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        GlassTextField(
            value = email,
            onValueChange = { email = it; edited() },
            label = stringResource(R.string.login_email),
            leadingIcon = Icons.Outlined.Email,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            error = when {
                !checked || validAccessEmail(email) -> null
                email.isBlank() -> stringResource(R.string.access_email_required)
                else -> stringResource(R.string.signup_invalid_email)
            }
        )

        GlassTextField(
            value = password,
            onValueChange = { password = it; edited() },
            label = stringResource(R.string.auth_password),
            leadingIcon = Icons.Outlined.Lock,
            modifier = Modifier.fillMaxWidth(),
            password = true,
            error = when {
                state.error == AuthError.INVALID_CREDENTIALS -> stringResource(R.string.login_invalid_credentials)
                checked && password.isEmpty() -> stringResource(R.string.access_password_required)
                else -> null
            }
        )

        if (state.passwordRecovery) TextButton(onClick = onRecoveryClick, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.login_forgot_password), color = Aqua, style = MaterialTheme.typography.titleSmall)
        }

        PrimaryButton(
            text = stringResource(R.string.login_submit),
            onClick = ::submit,
            modifier = Modifier.fillMaxWidth().padding(top = ConvocadosSpacing.Small),
            enabled = canLogin(email, password, state.isLoading),
            loading = state.isLoading,
            loadingLabel = stringResource(R.string.access_signing_in)
        )

        SecondaryGlassButton(
            text = stringResource(R.string.login_create_account),
            onClick = onSignupClick,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Language.entries.forEach { language ->
                TextButton(onClick = { onLanguageChange(language) }) {
                    Text(
                        text = language.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (language == currentLanguage) Coral else Cloud.copy(alpha = 0.62f),
                        fontWeight = if (language == currentLanguage) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 844)
@Composable
fun AuthScreenPreview() {
    FairplayTheme {
        ConvocadosBackdrop {
            AuthScreen(
                state = AuthState(),
                currentLanguage = Language.SPANISH,
                onLogin = { _, _ -> },
                onSignupClick = {},
                onClearError = {},
                onLanguageChange = {}
            )
        }
    }
}

/** Banner of 02 and 04 for a request that could not complete. */
@Composable
fun AccessErrorBanner(error: AuthError, failedTitle: Int, offlineDetail: Int, onRetry: () -> Unit) {
    InlineErrorBanner(
        title = stringResource(if (error == AuthError.OFFLINE) R.string.access_offline else failedTitle),
        message = stringResource(
            when (error) {
                AuthError.OFFLINE -> offlineDetail
                AuthError.RATE_LIMITED -> R.string.access_rate_limited
                else -> R.string.access_retry_detail
            }
        ),
        onRetry = onRetry
    )
}

@Composable
fun AccessSplash(error: AuthError? = null, errorEvent: String? = null, onRetry: () -> Unit = {}) {
    var showChecking by remember(error) { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(error) { if (error == null) { kotlinx.coroutines.delay(1000); showChecking = true } }
    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(108.dp).graphicsLayer { scaleX = 1.9f; scaleY = 1.9f }
            )
            Wordmark(label = stringResource(R.string.auth_title))
            Text(stringResource(R.string.access_tagline), style = MaterialTheme.typography.labelSmall, color = Cloud.copy(alpha = 0.7f))
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(ConvocadosSpacing.XLarge), horizontalAlignment = Alignment.CenterHorizontally) {
            if (error != null) {
                androidx.compose.runtime.key(errorEvent) {
                    InlineErrorBanner(title = stringResource(R.string.access_offline), message = stringResource(R.string.access_restore_failed), onRetry = onRetry, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            } else {
                if (showChecking) Text(stringResource(R.string.access_checking_session))
                CircularProgressIndicator(modifier = Modifier.padding(ConvocadosSpacing.Medium).size(28.dp), color = Coral, strokeWidth = 3.dp)
            }
        }
    }
}
