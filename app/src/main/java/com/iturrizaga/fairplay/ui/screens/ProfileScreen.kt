package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.features.auth.AuthUser
import com.iturrizaga.fairplay.features.profile.DeleteAccountError
import com.iturrizaga.fairplay.features.profile.DeleteAccountState
import com.iturrizaga.fairplay.features.profile.ProfileAction
import com.iturrizaga.fairplay.features.profile.ProfileState

@Composable
fun ProfileScreen(
    user: AuthUser?,
    player: Player?,
    language: Language,
    profile: ProfileState,
    onLanguageChange: (Language) -> Unit,
    onLogout: () -> Unit,
    onProfileAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier
) {
    profile.deleteAccount?.let { deleteAccount ->
        DeleteAccountDialog(deleteAccount, onProfileAction)
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(user?.name.orEmpty(), style = MaterialTheme.typography.headlineSmall)
        Text(user?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (user?.isAdmin == true) {
            Text(stringResource(R.string.profile_admin_badge), color = MaterialTheme.colorScheme.primary)
        }
        HorizontalDivider()
        if (player != null) PlayerStats(player)
        else Text(stringResource(R.string.profile_no_stats), style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider()
        Text(stringResource(R.string.language_title), style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Language.entries.forEach { option ->
                FilterChip(
                    selected = option == language,
                    onClick = { onLanguageChange(option) },
                    label = { Text(option.displayName) }
                )
            }
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Text(stringResource(R.string.profile_logout))
        }
        TextButton(
            onClick = { onProfileAction(ProfileAction.ShowDeleteAccount) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Text(stringResource(R.string.profile_delete_account))
        }
    }
}

@Composable
private fun DeleteAccountDialog(state: DeleteAccountState, onAction: (ProfileAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(ProfileAction.DismissDeleteAccount) },
        title = { Text(stringResource(R.string.profile_delete_account_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.profile_delete_account_message))
                OutlinedTextField(
                    value = state.password,
                    onValueChange = { onAction(ProfileAction.DeleteAccountPasswordChanged(it)) },
                    label = { Text(stringResource(R.string.auth_password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                state.error?.let {
                    Text(
                        text = stringResource(it.messageRes()),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAction(ProfileAction.ConfirmDeleteAccount) },
                enabled = state.canSubmit,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text(stringResource(R.string.profile_delete_account_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(ProfileAction.DismissDeleteAccount) }, enabled = !state.isSubmitting) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}

private fun DeleteAccountError.messageRes(): Int = when (this) {
    DeleteAccountError.INVALID_PASSWORD -> R.string.profile_delete_account_error_password
    DeleteAccountError.GENERIC -> R.string.profile_delete_account_error_generic
}
