package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.Wordmark
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.auth.AuthState
import com.iturrizaga.fairplay.features.auth.AppSession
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
    val message = state.error ?: if (state.isSessionExpired) stringResource(R.string.error_unauthorized) else null

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ConvocadosSpacing.XLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium, Alignment.CenterVertically)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(112.dp)
        )

        Wordmark(label = stringResource(R.string.auth_title))

        Text(
            text = stringResource(R.string.auth_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Cloud.copy(alpha = 0.62f)
        )

        Spacer(Modifier.height(ConvocadosSpacing.Large))

        GlassTextField(
            value = email,
            onValueChange = { email = it },
            label = stringResource(R.string.auth_email),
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
            error = message
        )

        PrimaryButton(
            text = stringResource(R.string.auth_login_button),
            onClick = { onLogin(email, password) },
            modifier = Modifier.fillMaxWidth().padding(top = ConvocadosSpacing.Small),
            enabled = email.isNotEmpty() && password.isNotEmpty(),
            loading = state.isLoading
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = ConvocadosSpacing.Small),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.auth_no_account),
                style = MaterialTheme.typography.labelMedium,
                color = Cloud.copy(alpha = 0.62f)
            )
            TextButton(onClick = onSignupClick) {
                Text(
                    stringResource(R.string.auth_signup_link),
                    color = Aqua,
                    fontWeight = FontWeight.Bold
                )
            }
        }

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

@Preview
@Composable
fun AuthScreenPreview() {
    FairplayTheme {
        AuthScreen(
            state = AuthState(),
            currentLanguage = Language.SPANISH,
            onLogin = { _, _ -> },
            onSignupClick = {},
            onLanguageChange = {}
        )
    }
}
