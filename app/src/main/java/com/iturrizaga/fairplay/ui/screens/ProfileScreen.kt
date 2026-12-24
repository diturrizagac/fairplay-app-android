package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.features.auth.AuthUser
import com.iturrizaga.fairplay.features.profile.DeleteAccountError
import com.iturrizaga.fairplay.features.profile.DeleteAccountState
import com.iturrizaga.fairplay.features.profile.ProfileAction
import com.iturrizaga.fairplay.features.profile.ProfileState
import com.iturrizaga.fairplay.features.profile.profilePresentation
import com.iturrizaga.fairplay.ui.components.Avatar
import com.iturrizaga.fairplay.ui.components.AvatarData
import com.iturrizaga.fairplay.ui.components.CardSkeleton
import com.iturrizaga.fairplay.ui.components.ConfirmationSnackbar
import com.iturrizaga.fairplay.ui.components.DesignSystemAlert
import com.iturrizaga.fairplay.ui.components.DesignSystemSheet
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.GlassTag
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.MaterialList
import com.iturrizaga.fairplay.ui.components.MaterialListRow
import com.iturrizaga.fairplay.ui.components.StatItem
import com.iturrizaga.fairplay.ui.components.TagTone
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Dusk
import com.iturrizaga.fairplay.ui.theme.FillTertiary
import com.iturrizaga.fairplay.ui.theme.RedCard

@Composable
fun ProfileScreen(
    user: AuthUser?,
    player: Player?,
    language: Language,
    profile: ProfileState,
    onLanguageChange: (Language) -> Unit,
    onLogout: () -> Unit,
    onEdit: (Player) -> Unit,
    onPayments: () -> Unit,
    playerLoading: Boolean,
    playerLoadFailed: Boolean,
    onRetryPlayers: () -> Unit,
    onProfileAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var showLanguage by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    val presentation = profilePresentation(user, player, language, profile.payments)
    if (showLogout) DesignSystemAlert(
        stringResource(R.string.profile_logout_title), stringResource(R.string.profile_logout_message),
        stringResource(R.string.profile_logout), { showLogout = false; onLogout() },
        stringResource(R.string.common_cancel), { showLogout = false }
    )
    if (showDelete) DesignSystemAlert(
        stringResource(R.string.profile_delete_account_title), stringResource(R.string.profile_delete_description),
        stringResource(R.string.profile_delete_account_confirm), { showDelete = false; onProfileAction(ProfileAction.ShowDeleteAccount) },
        stringResource(R.string.common_cancel), { showDelete = false }, destructive = true
    )
    if (showLanguage) DesignSystemSheet(onDismiss = { showLanguage = false }) {
        Text(stringResource(R.string.language_title), Modifier.padding(horizontal = ConvocadosSpacing.XLarge), style = MaterialTheme.typography.titleLarge)
        presentation.languages.forEach { item ->
            val selected = item == presentation.selectedLanguage
            MaterialListRow(
                item.displayName,
                Modifier.selectable(selected, role = Role.RadioButton) { showLanguage = false; onLanguageChange(item) },
                leading = { Text(stringResource(if (item == Language.SPANISH) R.string.profile_flag_spanish else R.string.profile_flag_english), Modifier.clearAndSetSemantics {}) },
                trailing = if (selected) {{ Icon(Icons.Outlined.Check, contentDescription = null, tint = Aqua) }} else null
            )
        }
        Spacer(Modifier.height(ConvocadosSpacing.XLarge))
    }
    profile.deleteAccount?.let { deleteAccount ->
        DeleteAccountDialog(deleteAccount, onProfileAction)
    }

    Box(modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ConvocadosSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XLarge)
    ) {
        if (playerLoadFailed) InlineErrorBanner(stringResource(R.string.profile_load_failed), message = stringResource(R.string.profile_retry_detail), onRetry = onRetryPlayers)
        if (profile.deleteFailed) InlineErrorBanner(stringResource(R.string.profile_delete_failed), message = stringResource(R.string.profile_retry_detail), onRetry = { onProfileAction(ProfileAction.ShowDeleteAccount) })
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Avatar(AvatarData(initials(user?.name.orEmpty()), Coral), size = 90.dp)
            Text(user?.name.orEmpty(), style = MaterialTheme.typography.headlineSmall, color = Cloud)
            Text(user?.email.orEmpty(), color = Cloud.copy(alpha = .62f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                player?.let { GlassTag(it.position.displayName(), tone = TagTone.CORAL); it.secondaryPosition?.let { secondary -> GlassTag(secondary.displayName()) } }
                if (presentation.showAdmin) GlassTag(stringResource(R.string.profile_admin_badge), tone = TagTone.FLOODLIGHT)
            }
        }
        if (playerLoading && player == null) CardSkeleton(Modifier.fillMaxWidth())
        player?.let { GlassCard(Modifier.fillMaxWidth()) { Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatItem(stringResource(R.string.player_games), it.totalGames.toString()); StatItem(stringResource(R.string.player_goals), it.goalsScored.toString()); StatItem(stringResource(R.string.player_wins), it.wins.toString())
        } } }
        MaterialList(Modifier.fillMaxWidth()) {
            ProfileRow(stringResource(R.string.profile_edit), Icons.Outlined.Person, Aqua, enabled = presentation.canEdit) { player?.let(onEdit) }
            ProfileRow(stringResource(R.string.language_title), Icons.Outlined.Language, LanguageTint, subtitle = language.displayName, showDivider = presentation.showPayments) { showLanguage = true }
            if (presentation.showPayments) ProfileRow(stringResource(R.string.profile_payment_methods), Icons.Outlined.Payments, Coral, showDivider = false, onClick = onPayments)
        }
        MaterialList(Modifier.fillMaxWidth()) {
            ProfileRow(stringResource(R.string.profile_logout), Icons.AutoMirrored.Outlined.Logout, Cloud) { showLogout = true }
            ProfileRow(stringResource(R.string.profile_delete_account), Icons.Outlined.Delete, RedCard, titleColor = RedCard, showDivider = false) { showDelete = true }
        }
    }
    if (profile.savedEvent > profile.shownSavedEvent) ConfirmationSnackbar(
        stringResource(R.string.profile_changes_saved), { onProfileAction(ProfileAction.SavedMessageShown) },
        Modifier.align(Alignment.BottomCenter).padding(ConvocadosSpacing.Medium), eventKey = profile.savedEvent
    )
    }
}

private val LanguageTint = Color(0xFFA78BFA)

@Composable
private fun ProfileRow(
    label: String, icon: ImageVector, tint: Color, subtitle: String? = null, titleColor: Color = Cloud,
    enabled: Boolean = true, showDivider: Boolean = true, onClick: () -> Unit
) {
    Column {
        Row(
            Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = onClick).heightIn(min = 56.dp)
                .alpha(if (enabled) 1f else 0.4f).padding(horizontal = ConvocadosSpacing.Medium, vertical = ConvocadosSpacing.XSmall),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
        ) {
            Box(Modifier.size(34.dp).background(FillTertiary, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(label, color = titleColor)
                if (subtitle != null) Text(subtitle, color = Cloud.copy(alpha = .62f), style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Cloud)
        }
        if (showDivider) HorizontalDivider(color = Cloud.copy(alpha = .15f))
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
                    error = if (state.error == DeleteAccountError.INVALID_PASSWORD) stringResource(R.string.profile_delete_account_error_password) else null,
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
                if (state.isSubmitting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = RedCard)
                else Text(stringResource(R.string.profile_delete_account_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(ProfileAction.DismissDeleteAccount) }, enabled = !state.isSubmitting) {
                Text(stringResource(R.string.common_cancel), color = Cloud)
            }
        }
    )
}
