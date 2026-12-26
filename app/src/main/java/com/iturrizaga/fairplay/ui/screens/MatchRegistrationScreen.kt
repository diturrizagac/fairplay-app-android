package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import com.iturrizaga.fairplay.ui.components.GlassTopBar
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationState
import com.iturrizaga.fairplay.features.matchregistration.RegistrationErrorPresentation
import com.iturrizaga.fairplay.features.matchregistration.presentRegistrationError
import com.iturrizaga.fairplay.features.matchregistration.MatchCallButton
import com.iturrizaga.fairplay.features.matchregistration.presentMatchCall
import com.iturrizaga.fairplay.ui.components.CardSkeleton
import com.iturrizaga.fairplay.ui.components.ListRowSkeleton
import com.iturrizaga.fairplay.ui.components.EmptyState
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import com.iturrizaga.fairplay.ui.components.Avatar
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.DesignSystemAlert
import com.iturrizaga.fairplay.ui.components.SecondaryGlassButton
import com.iturrizaga.fairplay.ui.components.MatchScore
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SectionHeader
import com.iturrizaga.fairplay.ui.components.SpotsProgressBar
import com.iturrizaga.fairplay.ui.components.StatusBadge
import com.iturrizaga.fairplay.ui.components.TagTone
import com.iturrizaga.fairplay.ui.components.formatCallDate
import com.iturrizaga.fairplay.ui.components.formatSoles
import com.iturrizaga.fairplay.ui.components.formatPerformance
import com.iturrizaga.fairplay.ui.components.rosterAvatar
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Dusk
import com.iturrizaga.fairplay.ui.theme.RedCard

@Composable
fun MatchRegistrationScreen(
    state: MatchRegistrationState,
    isRegistered: Boolean,
    onAction: (MatchRegistrationAction) -> Unit,
    currentMatch: Match? = state.match,
    currentUserId: String? = null,
    onArrangeTeams: (() -> Unit)? = null,
    onViewTeams: (() -> Unit)? = null,
    onViewMatches: () -> Unit = {}
) {
    val match = currentMatch ?: return
    val context = LocalContext.current
    val shareText = stringResource(R.string.matchcall_share_text, match.name, formatCallDate(match.date), match.location, match.shareUrl)
    val share = {
        val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
        context.startActivity(Intent.createChooser(intent, null))
        Unit
    }
    if (!state.hasLoaded) {
        MatchCallScaffold(title = stringResource(R.string.call_title), onBack = { onAction(MatchRegistrationAction.Cancel) }, onShare = share) { padding ->
            if (state.isLoading) {
                Column(Modifier.padding(padding).padding(ConvocadosSpacing.XLarge), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)) {
                    CardSkeleton()
                    SectionHeader(stringResource(R.string.call_organizer))
                    GlassCard(Modifier.fillMaxWidth()) { Column { ListRowSkeleton(); ListRowSkeleton() } }
                    SectionHeader(stringResource(R.string.call_roster))
                    GlassCard(Modifier.fillMaxWidth()) { Column { ListRowSkeleton(); ListRowSkeleton() } }
                }
            } else if (state.loadFailed) {
                EmptyState(
                    icon = Icons.Outlined.ErrorOutline,
                    title = stringResource(if (state.notFound) R.string.matchcall_not_found else R.string.matchcall_load_failed),
                    subtitle = if (state.notFound) null else stringResource(R.string.matchcall_retry_message),
                    action = { PrimaryButton(text = stringResource(if (state.notFound) R.string.matchcall_go_matches else R.string.matchcall_retry), onClick = { onAction(if (state.notFound) MatchRegistrationAction.Cancel else MatchRegistrationAction.Reload()) }) },
                    isError = true, modifier = Modifier.padding(padding).padding(top = 100.dp).semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        }
        return
    }
    val presentation = presentMatchCall(match, isRegistered, onArrangeTeams != null)
    if (presentation.cancelled) {
        EmptyState(icon = Icons.Outlined.ErrorOutline, title = stringResource(R.string.call_cancelled_title),
            subtitle = stringResource(R.string.call_cancelled_detail),
            action = { PrimaryButton(text = stringResource(R.string.call_view_matches), onClick = onViewMatches) },
            modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center).padding(ConvocadosSpacing.XLarge))
        return
    }
    val registrationError = presentRegistrationError(state.error)
    val canUnregister = presentation.showUnregister
    val canJoin = presentation.button == MatchCallButton.JOIN
    var showConfirmation by rememberSaveable(match.id) { mutableStateOf(false) }
    var showUnregister by rememberSaveable(match.id) { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(state.error, presentation.button) {
        if (presentation.button != MatchCallButton.JOIN || registrationError == RegistrationErrorPresentation.FULL || registrationError == RegistrationErrorPresentation.CLOSED) showConfirmation = false
    }
    androidx.compose.runtime.LaunchedEffect(state.unregisterError) {
        if (state.unregisterError) showUnregister = false
    }

    MatchCallScaffold(
        onShare = share,
        title = stringResource(R.string.call_title),
        onBack = { onAction(MatchRegistrationAction.Cancel) },
        titleStyle = MaterialTheme.typography.titleLarge,
        bottomBar = {
            if (presentation.button != MatchCallButton.NONE) {
                Column(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(
                        horizontal = ConvocadosSpacing.XLarge,
                        vertical = ConvocadosSpacing.Small
                    )
                ) {
                    if (canJoin) {
                        PrimaryButton(
                            text = stringResource(R.string.call_join),
                            onClick = { showConfirmation = true },
                            icon = Icons.Filled.Check,
                            enabled = !state.isConfirming && !state.loadFailed && !state.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (presentation.button == MatchCallButton.WAITLIST_JOIN || presentation.button == MatchCallButton.WAITLIST_LEAVE) {
                        val joining = presentation.button == MatchCallButton.WAITLIST_JOIN
                        SecondaryGlassButton(
                            text = stringResource(if (joining) R.string.matchcall_waitlist_join else R.string.matchcall_waitlist_leave),
                            onClick = { onAction(MatchRegistrationAction.WaitlistRequest(joining)) },
                            enabled = !state.loadFailed && !state.isLoading && state.waitlistRequestId == null,
                            icon = if (joining) Icons.Outlined.Schedule else null,
                            loading = state.waitlistRequestId != null,
                            loadingLabel = stringResource(if (state.waitlistJoining) R.string.matchcall_waitlist_joining else R.string.matchcall_waitlist_leaving),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        SecondaryGlassButton(
                            text = stringResource(R.string.matches_already_registered),
                            onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(padding).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()).padding(ConvocadosSpacing.XLarge),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
        ) {
            if (state.loadFailed) {
                InlineErrorBanner(modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }, title = stringResource(R.string.matchcall_offline), message = stringResource(R.string.matchcall_cached), onRetry = { onAction(MatchRegistrationAction.Reload()) })
            }
            state.finishClosedEventId?.let { androidx.compose.runtime.key(it) { InlineErrorBanner(modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }, title = stringResource(R.string.finish_conflict)) } }
            if (state.unregisterError) androidx.compose.runtime.key(state.unregisterErrorEventId) { InlineErrorBanner(title = stringResource(R.string.matchcall_leave_failed), onRetry = { onAction(MatchRegistrationAction.Unregister()) }) }
            if (registrationError == RegistrationErrorPresentation.CLOSED) androidx.compose.runtime.key(state.errorEventId) { InlineErrorBanner(title = stringResource(R.string.matchcall_closed)) }
            state.waitlistErrorJoin?.let { joining ->
                androidx.compose.runtime.key(state.waitlistErrorEventId) {
                    InlineErrorBanner(modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }, title = stringResource(if (joining) R.string.matchcall_join_failed else R.string.matchcall_leave_failed), message = stringResource(R.string.matchcall_retry_message), onRetry = { onAction(MatchRegistrationAction.WaitlistRequest(joining)) })
                }
            }
            MatchCallCard(match, presentation.status, if (state.payments && match.viewer.isRegistered && match.payment?.myStatus == "pending") { { onAction(MatchRegistrationAction.ShowPay(match)) } } else null, state.payments)
            if (presentation.showWaitlist) WaitlistCard(presentation.waitlistPosition, presentation.waitlistCount)
            if (presentation.showWaitlist && registrationError == RegistrationErrorPresentation.PROFILE) androidx.compose.runtime.key(state.errorEventId) {
                InlineErrorBanner(title = stringResource(R.string.matchcall_profile_required), actionLabel = stringResource(R.string.matchcall_complete_profile), onRetry = { onAction(MatchRegistrationAction.OpenProfile) })
            }
            if (presentation.showOrganizer && onArrangeTeams != null) {
                OrganizerSection(match, onArrangeTeams, presentation.canArrange, if (state.payments) { { onAction(MatchRegistrationAction.ShowPaymentSetup(match)) } } else null, if (presentation.showFinish) { { onAction(MatchRegistrationAction.ShowFinish(match)) } } else null)
            }
            if (presentation.showTeams && onViewTeams != null) {
                SecondaryGlassButton(text = stringResource(R.string.teams_view), onClick = onViewTeams, modifier = Modifier.fillMaxWidth())
            }
            if (match.registeredPlayers.isNotEmpty()) {
                RegisteredRoster(match, currentUserId)
            }
            if (match.status == MatchStatus.READY || match.status == MatchStatus.FINISHED) {
                if (match.status == MatchStatus.FINISHED) MatchScore(match.teams)
                match.teams.forEach { team ->
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(ConvocadosSpacing.Medium), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
                            Text(team.name, style = MaterialTheme.typography.titleMedium)
                            team.members.forEach { member ->
                                Text(if (match.status == MatchStatus.FINISHED && member.goalsScored > 0) stringResource(R.string.matchcall_scorer, member.playerName, member.goalsScored) else member.playerName)
                            }
                        }
                    }
                }
            }
            if (canUnregister) {
                TextButton(onClick = { showUnregister = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.call_unregister_link), color = RedCard)
                }
            }

        }
    }

    if (showConfirmation && (canJoin || state.isConfirming)) {
        ConfirmRegistrationSheet(
            match = match,
            state = state,
            onConfirm = { onAction(MatchRegistrationAction.Confirm()) },
            onActionProfile = { onAction(MatchRegistrationAction.OpenProfile) },
            onDismiss = { showConfirmation = false }
        )
    }
    if (showUnregister && canUnregister) {
        UnregisterDialog(
            match = match,
            onDismiss = { showUnregister = false },
            busy = state.isUnregistering,
            onConfirm = { onAction(MatchRegistrationAction.Unregister()) }
        )
    }
}

@Composable
private fun MatchCallCard(match: Match, callStatus: com.iturrizaga.fairplay.features.matchregistration.MatchCallStatus, onPay: (() -> Unit)?, paymentsEnabled: Boolean) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
        ) {
            val (status, tone) = when (callStatus) {
                com.iturrizaga.fairplay.features.matchregistration.MatchCallStatus.OPEN -> R.string.call_open to TagTone.CORAL
                com.iturrizaga.fairplay.features.matchregistration.MatchCallStatus.FULL -> R.string.call_full to TagTone.GLASS
                com.iturrizaga.fairplay.features.matchregistration.MatchCallStatus.READY -> R.string.match_status_ready to TagTone.FLOODLIGHT
                com.iturrizaga.fairplay.features.matchregistration.MatchCallStatus.FINISHED -> R.string.match_status_finished to TagTone.GLASS
                com.iturrizaga.fairplay.features.matchregistration.MatchCallStatus.OTHER -> match.status.nameRes to TagTone.GLASS
            }
            val ratio = stringResource(R.string.matches_spots_ratio, match.registeredCount, match.maxPlayers)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatusBadge(stringResource(status), tone)
                if (callStatus == com.iturrizaga.fairplay.features.matchregistration.MatchCallStatus.OPEN) {
                    StatusBadge(
                        stringResource(R.string.matches_spots_left, match.spotsLeft),
                        TagTone.FLOODLIGHT
                    )
                } else if (callStatus == com.iturrizaga.fairplay.features.matchregistration.MatchCallStatus.FULL) {
                    StatusBadge(ratio, TagTone.AQUA)
                }
            }
            Text(formatCallDate(match.date), style = MaterialTheme.typography.headlineLarge)
            Row(
                horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Place, contentDescription = null, tint = Cloud.copy(alpha = 0.78f), modifier = Modifier.size(18.dp))
                Text(
                    stringResource(R.string.matches_match_metadata, match.location, stringResource(match.matchType.nameRes)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Cloud.copy(alpha = 0.78f)
                )
            }
            val payLabel = stringResource(R.string.payments_pay_title)
            match.payment?.takeIf { paymentsEnabled }?.let { payment ->
                Row(
                    modifier = if (onPay != null) Modifier.clickable(onClickLabel = payLabel, role = Role.Button, onClick = onPay).heightIn(min = 48.dp) else Modifier,
                    horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Payments, contentDescription = null, tint = Cloud.copy(alpha = 0.78f), modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.matchcall_fee, formatSoles(payment.feePerPlayerCents)), style = MaterialTheme.typography.bodyMedium, color = Cloud.copy(alpha = 0.78f))
                }
            }
            if (paymentsEnabled && match.payment?.myStatus == "reported") Text(stringResource(R.string.payments_awaiting), style = MaterialTheme.typography.bodyMedium, color = Cloud.copy(alpha = 0.78f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.call_roster), style = MaterialTheme.typography.titleSmall)
                Text(ratio, style = MaterialTheme.typography.titleMedium)
            }
            SpotsProgressBar(match.registeredCount, match.maxPlayers)
        }
    }
}

@Composable
private fun OrganizerSection(match: Match, onArrangeTeams: () -> Unit, canArrange: Boolean, onPaymentSetup: (() -> Unit)?, onFinish: (() -> Unit)?) {
    Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
        SectionHeader(stringResource(R.string.call_organizer))
        GlassCard(Modifier.fillMaxWidth()) {
            Column {
                OrganizerRow(
                    icon = Icons.Outlined.Shuffle,
                    tint = Aqua,
                    title = stringResource(R.string.match_arrange_teams),
                    subtitle = stringResource(R.string.call_confirmed_count, match.registeredCount, match.maxPlayers),
                    enabled = canArrange,
                    onClick = onArrangeTeams
                )
                if (onPaymentSetup != null) {
                    HorizontalDivider(color = Cloud.copy(alpha = 0.16f))
                    OrganizerRow(
                        icon = Icons.Outlined.Payments,
                        tint = Coral,
                        title = stringResource(R.string.matchcall_payment_setup),
                        subtitle = match.payment?.summary?.let {
                            stringResource(R.string.matchcall_collected, formatSoles(it.collectedCents), formatSoles(it.courtTotalCents))
                        },
                        onClick = onPaymentSetup
                    )
                }
                if (onFinish != null) {
                    HorizontalDivider(color = Cloud.copy(alpha = 0.16f))
                    OrganizerRow(
                        icon = Icons.Outlined.Flag,
                        tint = Aqua,
                        title = stringResource(R.string.matchcall_finish),
                        onClick = onFinish
                    )
                }
            }
        }
    }
}

@Composable
private fun OrganizerRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = ConvocadosSpacing.XLarge * 2)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(ConvocadosSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
    ) {
        Box(
            modifier = Modifier.size(36.dp).background(Cloud.copy(alpha = 0.12f), ConvocadosShapes.Capsule),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxSmall)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Cloud.copy(alpha = 0.78f)) }
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Cloud.copy(alpha = if (enabled) 1f else 0.45f)
        )
    }
}

@Composable
private fun RegisteredRoster(match: Match, currentUserId: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
        SectionHeader(stringResource(R.string.call_roster))
        GlassCard(Modifier.fillMaxWidth()) {
            Column {
                match.registeredPlayers.forEachIndexed { index, player ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(
                            horizontal = ConvocadosSpacing.Medium,
                            vertical = ConvocadosSpacing.Small
                        ),
                        horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(rosterAvatar(player.name, index).copy(contentDescription = null))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxSmall)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(player.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f, fill = false))
                                if (player.userId == currentUserId) StatusBadge(stringResource(R.string.call_you), TagTone.CORAL)
                            }
                            Text(
                                stringResource(
                                    R.string.call_player_level,
                                    player.position.displayName(),
                                    formatPerformance(player.performance)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = Cloud.copy(alpha = 0.78f)
                            )
                        }
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = stringResource(R.string.matches_registered_check),
                            tint = Aqua
                        )
                    }
                    if (index < match.registeredPlayers.lastIndex) {
                        HorizontalDivider(color = Cloud.copy(alpha = 0.16f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WaitlistCard(position: Int?, count: Int) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.matchcall_waitlist_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    if (position == null) stringResource(R.string.matchcall_waitlist_description)
                    else stringResource(R.string.matchcall_waitlist_position, position),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            StatusBadge(stringResource(R.string.matchcall_waitlist_count, count), TagTone.FLOODLIGHT)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfirmRegistrationSheet(
    match: Match,
    state: MatchRegistrationState,
    onConfirm: () -> Unit,
    onActionProfile: () -> Unit,
    onDismiss: () -> Unit
) {
    val isConfirming by rememberUpdatedState(state.isConfirming)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !isConfirming }
    )
    ModalBottomSheet(
        onDismissRequest = { if (!state.isConfirming) onDismiss() },
        sheetState = sheetState,
        containerColor = Dusk,
        shape = ConvocadosShapes.Sheet
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                start = ConvocadosSpacing.XLarge,
                end = ConvocadosSpacing.XLarge,
                bottom = ConvocadosSpacing.Medium
            ),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
        ) {
            if (state.error != null) {
                val profile = presentRegistrationError(state.error) == RegistrationErrorPresentation.PROFILE
                androidx.compose.runtime.key(state.errorEventId) { InlineErrorBanner(
                    title = stringResource(if (profile) R.string.matchcall_profile_required else R.string.matchcall_join_failed),
                    message = if (profile) null else stringResource(R.string.matchcall_retry_message),
                    onRetry = if (profile) { { onActionProfile() } } else onConfirm,
                    actionLabel = if (profile) stringResource(R.string.matchcall_complete_profile) else null
                ) }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).background(Coral.copy(alpha = 0.18f), ConvocadosShapes.Capsule),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.SportsSoccer, contentDescription = null, tint = Coral)
                }
                Column {
                    Text(stringResource(R.string.call_confirm), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.matches_match_metadata, formatCallDate(match.date), match.location),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Cloud.copy(alpha = 0.78f)
                    )
                }
            }
            match.payment?.takeIf { state.payments }?.let { payment ->
                GlassCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(stringResource(R.string.matchcall_court_contribution))
                            Text(stringResource(R.string.matchcall_payment_methods), style = MaterialTheme.typography.bodySmall)
                        }
                        Text(stringResource(R.string.matchcall_amount, formatSoles(payment.feePerPlayerCents)))
                    }
                }
            }
            Spacer(Modifier.padding(top = ConvocadosSpacing.XxSmall))
            PrimaryButton(
                text = stringResource(R.string.call_confirm_join),
                onClick = onConfirm,
                icon = Icons.Filled.Check,
                enabled = !state.isConfirming,
                loading = state.isConfirming,
                loadingLabel = stringResource(R.string.matchcall_joining),
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                onClick = onDismiss,
                enabled = !state.isConfirming,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(
                    stringResource(R.string.call_confirm_cancel),
                    color = if (state.isConfirming) Cloud.copy(alpha = 0.45f) else Aqua
                )
            }
        }
    }
}

@Composable
private fun UnregisterDialog(match: Match, busy: Boolean, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    if (busy) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.call_unregister_title)) },
            text = { Text(stringResource(R.string.call_unregister_body, formatCallDate(match.date, capitalize = false))) },
            confirmButton = { androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(24.dp), color = RedCard, strokeWidth = 2.dp) },
            dismissButton = { TextButton(onClick = {}, enabled = false) { Text(stringResource(R.string.common_cancel)) } },
            shape = ConvocadosShapes.Sheet,
            containerColor = com.iturrizaga.fairplay.ui.theme.Night700
        )
        return
    }
    DesignSystemAlert(
        title = stringResource(R.string.call_unregister_title),
        message = stringResource(R.string.call_unregister_body, formatCallDate(match.date, capitalize = false)),
        confirmLabel = stringResource(R.string.call_unregister_confirm),
        onConfirm = onConfirm,
        dismissLabel = stringResource(R.string.common_cancel),
        onDismiss = onDismiss,
        destructive = true
    )
}

@Composable
private fun MatchCallScaffold(title: String, onBack: () -> Unit, onShare: () -> Unit,
    bottomBar: @Composable () -> Unit = {}, titleStyle: TextStyle = MaterialTheme.typography.headlineSmall,
    content: @Composable (PaddingValues) -> Unit) {
    Scaffold(containerColor = Color.Transparent, topBar = {
        GlassTopBar {
            Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) }
                Text(title, style = titleStyle, modifier = Modifier.weight(1f))
                IconButton(onClick = onShare) { Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.matchcall_share)) }
            }
        }
    }, bottomBar = bottomBar, content = content)
}
