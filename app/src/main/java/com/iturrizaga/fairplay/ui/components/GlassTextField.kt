package com.iturrizaga.fairplay.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.RedCard

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    password: Boolean = false,
    error: String? = null,
    keyboardOptions: KeyboardOptions = if (password) {
        KeyboardOptions(keyboardType = KeyboardType.Password)
    } else {
        KeyboardOptions.Default
    },
    trailingIcon: (@Composable () -> Unit)? = null
) {
    var passwordVisible by rememberSaveable(password) { mutableStateOf(false) }
    val supportingText: (@Composable () -> Unit)? = error?.let { message -> { Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) } }

    val surfaceColor = materialSurfaceColor()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.heightIn(min = 56.dp),
        enabled = enabled,
        shape = ConvocadosShapes.Input,
        label = { Text(label) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null) },
        trailingIcon = if (password) {
            {
                IconButton(onClick = { passwordVisible = !passwordVisible }, enabled = enabled) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(
                            if (passwordVisible) R.string.ds_hide_password else R.string.ds_show_password
                        )
                    )
                }
            }
        } else {
            trailingIcon
        },
        isError = error != null,
        supportingText = supportingText,
        visualTransformation = if (password && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = keyboardOptions,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = surfaceColor,
            unfocusedContainerColor = surfaceColor,
            errorContainerColor = surfaceColor,
            disabledContainerColor = surfaceColor,
            focusedBorderColor = Aqua,
            unfocusedBorderColor = Cloud.copy(alpha = 0.50f),
            errorBorderColor = RedCard,
            focusedLabelColor = Aqua,
            unfocusedLabelColor = Cloud.copy(alpha = 0.75f),
            errorLabelColor = RedCard,
            errorSupportingTextColor = RedCard,
            cursorColor = Aqua,
            errorCursorColor = RedCard
        )
    )
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 130)
@Composable
private fun GlassTextFieldPreview() = ComponentPreview {
    GlassTextField(
        value = "convocados",
        onValueChange = {},
        label = stringResource(R.string.auth_password),
        leadingIcon = Icons.Outlined.Lock,
        modifier = Modifier.fillMaxWidth(),
        password = true,
        error = stringResource(R.string.profile_delete_account_error_password)
    )
}
