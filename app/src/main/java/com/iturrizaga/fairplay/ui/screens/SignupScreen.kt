package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.features.auth.AuthState
import com.iturrizaga.fairplay.features.auth.SIGNUP_MIN_PASSWORD_LENGTH
import com.iturrizaga.fairplay.features.auth.canSignup
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.Wordmark
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.FairplayTheme

@Composable
fun SignupScreen(
    state: AuthState,
    onSignup: (email: String, password: String, name: String) -> Unit,
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ConvocadosSpacing.XLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium, Alignment.CenterVertically)
    ) {
        Wordmark(label = stringResource(R.string.auth_title))

        Text(
            text = stringResource(R.string.signup_title),
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = stringResource(R.string.signup_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Cloud.copy(alpha = 0.62f)
        )

        Spacer(Modifier.height(ConvocadosSpacing.Medium))

        GlassTextField(
            value = name,
            onValueChange = { name = it },
            label = stringResource(R.string.signup_name),
            leadingIcon = Icons.Outlined.Person,
            modifier = Modifier.fillMaxWidth()
        )

        GlassTextField(
            value = email,
            onValueChange = { email = it },
            label = stringResource(R.string.signup_email),
            leadingIcon = Icons.Outlined.Email,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        GlassTextField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.signup_password),
            leadingIcon = Icons.Outlined.Lock,
            modifier = Modifier.fillMaxWidth(),
            password = true
        )

        Text(
            text = stringResource(R.string.signup_password_min, SIGNUP_MIN_PASSWORD_LENGTH),
            style = MaterialTheme.typography.labelMedium,
            color = Cloud.copy(alpha = 0.62f),
            modifier = Modifier.fillMaxWidth().padding(horizontal = ConvocadosSpacing.XxSmall)
        )

        GlassTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = stringResource(R.string.signup_confirm_password),
            leadingIcon = Icons.Outlined.Lock,
            modifier = Modifier.fillMaxWidth(),
            password = true
        )

        if (state.error != null) {
            InlineErrorBanner(title = state.error)
        }

        PrimaryButton(
            text = stringResource(R.string.signup_create_button),
            onClick = { onSignup(email, password, name) },
            modifier = Modifier.fillMaxWidth().padding(top = ConvocadosSpacing.Small),
            enabled = canSignup(name, email, password, confirmPassword),
            loading = state.isLoading
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = ConvocadosSpacing.Medium),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.signup_has_account),
                style = MaterialTheme.typography.labelMedium,
                color = Cloud.copy(alpha = 0.62f)
            )
            TextButton(onClick = onLoginClick) {
                Text(stringResource(R.string.signup_login_link), color = Aqua, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview
@Composable
fun SignupScreenPreview() {
    FairplayTheme {
        SignupScreen(
            state = AuthState(),
            onSignup = { _, _, _ -> },
            onBackClick = {},
            onLoginClick = {}
        )
    }
}
