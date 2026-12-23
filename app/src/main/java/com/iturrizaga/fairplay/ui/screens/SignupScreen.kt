package com.iturrizaga.fairplay.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.features.auth.AuthState
import com.iturrizaga.fairplay.features.auth.SIGNUP_MIN_PASSWORD_LENGTH
import com.iturrizaga.fairplay.features.auth.canSignup
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.ConvocadosBackdrop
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
    val duplicateEmail = state.error == stringResource(R.string.signup_duplicate_server_message)


    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ConvocadosSpacing.XLarge, vertical = ConvocadosSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back)
            )
        }

        Text(
            text = stringResource(R.string.signup_heading),
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = stringResource(R.string.signup_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = Cloud.copy(alpha = 0.62f)
        )

        Spacer(Modifier.height(ConvocadosSpacing.Medium))

        SignupField(
            value = name,
            onValueChange = { name = it },
            label = stringResource(R.string.signup_display_name),
            icon = Icons.Outlined.Person,
            validation = if (name.isBlank()) stringResource(R.string.signup_name_required) else null
        )

        SignupField(
            value = email,
            onValueChange = { email = it },
            label = stringResource(R.string.login_email),
            icon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            serverError = if (duplicateEmail) stringResource(R.string.signup_duplicate_email) else null,
            validation = if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                stringResource(R.string.signup_invalid_email)
            } else null
        )

        SignupField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.signup_password),
            icon = Icons.Outlined.Lock,
            keyboardType = KeyboardType.Password,
            validation = if (password.length < SIGNUP_MIN_PASSWORD_LENGTH) {
                stringResource(R.string.signup_password_min, SIGNUP_MIN_PASSWORD_LENGTH)
            } else null
        )

        SignupField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = stringResource(R.string.signup_repeat_password),
            icon = Icons.Outlined.Lock,
            keyboardType = KeyboardType.Password,
            validation = if (confirmPassword.isEmpty() || confirmPassword != password) {
                stringResource(R.string.signup_repeat_error)
            } else null
        )

        if (state.error != null && !duplicateEmail) {
            InlineErrorBanner(title = state.error)
        }

        Text(
            text = stringResource(R.string.signup_terms_footer, SIGNUP_MIN_PASSWORD_LENGTH),
            style = MaterialTheme.typography.bodySmall,
            color = Cloud.copy(alpha = 0.78f)
        )

        PrimaryButton(
            text = stringResource(R.string.signup_continue),
            onClick = { onSignup(email, password, name) },
            modifier = Modifier.fillMaxWidth().padding(top = ConvocadosSpacing.Small),
            enabled = canSignup(name, email, password, confirmPassword),
            loading = state.isLoading
        )

        TextButton(onClick = onLoginClick, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.signup_login_link), color = Aqua)
        }
    }
}

@Composable
private fun SignupField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    validation: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    serverError: String? = null
) {
    var wasFocused by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    var showServerError by remember(serverError) { mutableStateOf(serverError != null) }

    GlassTextField(
        value = value,
        onValueChange = {
            showServerError = false
            onValueChange(it)
        },
        label = label,
        leadingIcon = icon,
        modifier = Modifier.fillMaxWidth().onFocusChanged {
            isFocused = it.hasFocus
            if (it.hasFocus) wasFocused = true
        },
        error = serverError.takeIf { showServerError } ?: validation.takeIf { wasFocused && !isFocused },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        password = keyboardType == KeyboardType.Password
    )
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 844)
@Composable
fun SignupScreenPreview() {
    FairplayTheme {
        ConvocadosBackdrop {
            SignupScreen(
                state = AuthState(),
                onSignup = { _, _, _ -> },
                onBackClick = {},
                onLoginClick = {}
            )
        }
    }
}
