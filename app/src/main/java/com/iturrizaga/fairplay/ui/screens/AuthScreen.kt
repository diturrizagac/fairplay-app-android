package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.features.auth.AuthState
import com.iturrizaga.fairplay.ui.theme.FairplayTheme

@Composable
fun AuthScreen(
    state: AuthState,
    currentLanguage: Language,
    onLogin: (email: String, password: String) -> Unit,
    onSignupClick: () -> Unit,
    onLanguageChange: (Language) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    // AuthState exposes error text, and the API maps HTTP 401 to this exception message.
    val invalidCredentials = state.error != null && state.error == APIError.Unauthorized().message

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
            onValueChange = { email = it },
            label = stringResource(R.string.login_email),
            leadingIcon = Icons.Outlined.Email,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        GlassTextField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.auth_password),
            leadingIcon = Icons.Outlined.Lock,
            modifier = Modifier.fillMaxWidth(),
            password = true,
            error = if (invalidCredentials) stringResource(R.string.login_invalid_credentials) else null
        )

        if (state.error != null && !invalidCredentials) {
            InlineErrorBanner(title = stringResource(R.string.login_connection_error))
        }

        // Password recovery has no route or API in this build.
        Text(
            text = stringResource(R.string.login_forgot_password),
            color = Aqua,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.End)
        )

        PrimaryButton(
            text = stringResource(R.string.login_submit),
            onClick = { onLogin(email, password) },
            modifier = Modifier.fillMaxWidth().padding(top = ConvocadosSpacing.Small),
            enabled = email.isNotEmpty() && password.isNotEmpty() && !state.isLoading,
            loading = state.isLoading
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
                onLanguageChange = {}
            )
        }
    }
}
