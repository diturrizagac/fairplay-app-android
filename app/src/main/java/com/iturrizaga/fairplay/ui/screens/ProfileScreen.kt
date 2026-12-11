package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.features.auth.AuthUser
import com.iturrizaga.fairplay.features.profile.DeleteAccountError
import com.iturrizaga.fairplay.features.profile.DeleteAccountState
import com.iturrizaga.fairplay.features.profile.ProfileAction
import com.iturrizaga.fairplay.features.profile.ProfileState
import com.iturrizaga.fairplay.ui.components.Avatar
import com.iturrizaga.fairplay.ui.components.AvatarData
import com.iturrizaga.fairplay.ui.components.DestructiveButton
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.GlassSegmentedControl
import com.iturrizaga.fairplay.ui.components.GlassTag
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.SecondaryGlassButton
import com.iturrizaga.fairplay.ui.components.SectionHeader
import com.iturrizaga.fairplay.ui.components.TagTone
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Dusk
import com.iturrizaga.fairplay.ui.theme.RedCard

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
            .padding(ConvocadosSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XLarge)
    ) {
        GlassCard(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
            ) {
                Avatar(AvatarData(initials(user?.name.orEmpty()), Coral), size = 64.dp)
                Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxSmall)) {
                    Text(user?.name.orEmpty(), style = MaterialTheme.typography.titleLarge, color = Cloud)
                    Text(user?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = Cloud.copy(alpha = 0.62f))
                    if (user?.isAdmin == true) {
                        GlassTag(stringResource(R.string.profile_admin_badge), tone = TagTone.CORAL)
                    }
                }
            }
        }

        if (player != null) {
            PlayerStats(player)
        } else {
            Text(
                stringResource(R.string.profile_no_stats),
                style = MaterialTheme.typography.bodyMedium,
                color = Cloud.copy(alpha = 0.62f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
            SectionHeader(stringResource(R.string.language_title))
            GlassSegmentedControl(
                labels = Language.entries.map { it.displayName },
                selectedIndex = Language.entries.indexOf(language),
                onSegmentSelected = { onLanguageChange(Language.entries[it]) }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
            SecondaryGlassButton(
                text = stringResource(R.string.profile_logout),
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            )
            DestructiveButton(
                text = stringResource(R.string.profile_delete_account),
                onClick = { onProfileAction(ProfileAction.ShowDeleteAccount) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DeleteAccountDialog(state: DeleteAccountState, onAction: (ProfileAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(ProfileAction.DismissDeleteAccount) },
        containerColor = Dusk.copy(alpha = 0.96f),
        titleContentColor = Cloud,
        textContentColor = Cloud.copy(alpha = 0.78f),
        shape = ConvocadosShapes.Card,
        title = { Text(stringResource(R.string.profile_delete_account_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
                Text(stringResource(R.string.profile_delete_account_message))
                GlassTextField(
                    value = state.password,
                    onValueChange = { onAction(ProfileAction.DeleteAccountPasswordChanged(it)) },
                    label = stringResource(R.string.auth_password),
                    leadingIcon = Icons.Outlined.Lock,
                    password = true,
                    enabled = !state.isSubmitting,
                    error = state.error?.let { stringResource(it.messageRes()) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAction(ProfileAction.ConfirmDeleteAccount) },
                enabled = state.canSubmit,
                colors = ButtonDefaults.textButtonColors(contentColor = RedCard)
            ) {
                Text(stringResource(R.string.profile_delete_account_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(ProfileAction.DismissDeleteAccount) }, enabled = !state.isSubmitting) {
                Text(stringResource(R.string.common_cancel), color = Cloud)
            }
        }
    )
}

private fun DeleteAccountError.messageRes(): Int = when (this) {
    DeleteAccountError.INVALID_PASSWORD -> R.string.profile_delete_account_error_password
    DeleteAccountError.GENERIC -> R.string.profile_delete_account_error_generic
}
