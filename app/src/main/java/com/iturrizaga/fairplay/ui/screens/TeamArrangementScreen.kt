package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.features.teamarrangement.*
import com.iturrizaga.fairplay.ui.components.*
import com.iturrizaga.fairplay.ui.theme.*

@Composable
fun TeamArrangementScreen(state: TeamArrangementState, onAction: (TeamArrangementAction) -> Unit, currentUserId: String? = null) {
    val match = state.match ?: return
    val presentation = presentTeams(state)
    val build = { onAction(TeamArrangementAction.Balance()) }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            GlassTopBar {
                Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onAction(TeamArrangementAction.Close) }, enabled = !state.isBalancing) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                    Text(stringResource(if (presentation.hasTeams) R.string.teams_title else R.string.teams_build_title), Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                    if (presentation.hasTeams && presentation.showActions) {
                        IconButton(onClick = build, enabled = presentation.canBuild) {
                            Icon(Icons.Outlined.Shuffle, stringResource(R.string.teams_redo))
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (presentation.showActions) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (presentation.showNotEnough) Text(stringResource(R.string.teams_not_enough), style = MaterialTheme.typography.bodySmall, color = LabelSecondary)
                    if (presentation.hasTeams) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryGlassButton(stringResource(R.string.teams_redo), build, Modifier.weight(1f), enabled = presentation.canBuild, loading = state.isBalancing, loadingLabel = stringResource(R.string.teams_building))
                            PrimaryButton(stringResource(R.string.teams_confirm), { onAction(TeamArrangementAction.Close) }, Modifier.weight(1.7f), enabled = !state.isBalancing, icon = Icons.Outlined.Check)
                        }
                    } else {
                        PrimaryButton(stringResource(R.string.teams_build), build, Modifier.fillMaxWidth(), enabled = presentation.canBuild, icon = Icons.Outlined.Shuffle, loading = state.isBalancing, loadingLabel = stringResource(R.string.teams_building))
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.refreshed) androidx.compose.runtime.key(state.changeErrorEventId) { InlineErrorBanner(title = stringResource(R.string.teams_changed), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            presentation.errorTitle?.let { title ->
                androidx.compose.runtime.key(state.errorEventId) { InlineErrorBanner(title = stringResource(title), message = stringResource(R.string.teams_try_again), onRetry = build, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            }
            if (!presentation.hasTeams) {
                GlassCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Shuffle, null, tint = Aqua, modifier = Modifier.size(28.dp))
                        Column {
                            Text(stringResource(R.string.teams_even_title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.teams_even_description), style = MaterialTheme.typography.bodySmall, color = LabelSecondary)
                        }
                    }
                }
                Text(stringResource(R.string.teams_roster, match.registeredCount), style = MaterialTheme.typography.labelMedium, color = LabelSecondary)
                GlassCard(Modifier.fillMaxWidth()) {
                    Column {
                        match.registeredPlayers.forEachIndexed { index, player ->
                            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Avatar(rosterAvatar(player.name, index), size = 34.dp)
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(player.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        if (player.userId == currentUserId) Text(stringResource(R.string.teams_you), Modifier.padding(start = 6.dp).clip(RoundedCornerShape(8.dp)).background(Coral).padding(horizontal = 6.dp, vertical = 2.dp), color = Midnight, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(stringResource(R.string.teams_player_level, stringResource(teamPositionLabel(player.position)), formatPerformance(player.performance)), style = MaterialTheme.typography.bodySmall, color = LabelSecondary)
                                }
                                Icon(Icons.Outlined.Check, null, tint = Aqua)
                            }
                            if (index < match.registeredPlayers.lastIndex) HorizontalDivider(color = Separator)
                        }
                    }
                }
            } else {
                match.balance?.let { BalanceCard(it, match.teams, presentation.tone) }
                match.teams.chunked(2).forEachIndexed { row, teams ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        teams.forEachIndexed { column, team -> TeamColumn(team, row * 2 + column, Modifier.weight(1f), if (presentation.canEditPlayers) { member -> onAction(TeamArrangementAction.SelectPlayer(member.playerId)) } else null) }
                        if (teams.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
    PlayerActionsSheet(state, onAction)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerActionsSheet(state: TeamArrangementState, onAction: (TeamArrangementAction) -> Unit) {
    val presentation = presentPlayerActions(state) ?: return
    val match = state.match ?: return
    val player = presentation.player
    val target = presentation.targets.firstOrNull { it.id == state.swapTeamId }
    fun teamName(team: Team): String = ('A' + match.teams.indexOf(team)).toString()
    if (!state.confirmingRemove) {
        // While a change is being saved the sheet stays open, so its result has somewhere to show.
        val busy by rememberUpdatedState(presentation.busy)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { !busy || it != SheetValue.Hidden })
        ModalBottomSheet(sheetState = sheetState, onDismissRequest = { if (!presentation.busy) onAction(TeamArrangementAction.DismissPlayer) }, containerColor = Night700) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(rosterAvatar(player.playerName, match.teams.indexOf(presentation.source)), size = 40.dp)
                    Column {
                        Text(player.playerName, style = MaterialTheme.typography.titleMedium)
                        Text(if (target != null) stringResource(R.string.teams_swap_header, teamName(target)) else stringResource(R.string.teams_player_details, stringResource(teamPositionLabel(player.assignedPosition)), player.performance?.let(::formatPerformance) ?: "–", teamName(presentation.source)), style = MaterialTheme.typography.bodySmall, color = LabelSecondary)
                    }
                }
                state.changeError?.let {
                    androidx.compose.runtime.key(state.changeErrorEventId) {
                        InlineErrorBanner(title = stringResource(presentation.errorLabel), message = presentation.errorMessage?.let { stringResource(it) }, onRetry = if (presentation.canRetry) ({ state.failedChange?.let { onAction(it.copy()) } }) else null, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    }
                }
                GlassCard(Modifier.fillMaxWidth()) {
                    Column {
                        if (target == null) {
                            presentation.targets.forEach { team ->
                                Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(enabled = !presentation.busy) { onAction(presentation.move(team)) }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Outlined.Shuffle, contentDescription = null, tint = Aqua)
                                    Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.teams_move_to, teamName(team)))
                                    val previews = state.previews
                                    if (previews == null) Spacer(Modifier.padding(top = 4.dp).size(width = 120.dp, height = 8.dp).clip(RoundedCornerShape(4.dp)).background(Fill))
                                    else previews[team.id]?.let { Text(stringResource(R.string.teams_preview, it), style = MaterialTheme.typography.bodySmall, color = LabelSecondary) }
                                    }
                                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
                                }
                                HorizontalDivider(color = Separator)
                            }
                            presentation.targets.forEach { team ->
                                Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(enabled = !presentation.busy) { onAction(TeamArrangementAction.SelectSwapTeam(team.id)) }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Outlined.People, contentDescription = null, tint = Aqua)
                                    Column(Modifier.weight(1f)) {
                                        Text(stringResource(presentation.swapLabel, teamName(team)))
                                        Text(stringResource(R.string.teams_swap_hint, teamName(team)), style = MaterialTheme.typography.bodySmall, color = LabelSecondary)
                                    }
                                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
                                }
                                HorizontalDivider(color = Separator)
                            }
                            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(enabled = !presentation.busy) { onAction(TeamArrangementAction.ConfirmRemove) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Outlined.Close, contentDescription = null, tint = RedCard)
                                Text(stringResource(R.string.teams_remove), color = RedCard)
                            }
                        } else {
                            target.members.forEach { other ->
                                Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(enabled = !presentation.busy) { onAction(presentation.swap(target, other)) }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Avatar(rosterAvatar(other.playerName, match.teams.indexOf(target)), size = 32.dp)
                                    Column {
                                        Text(other.playerName)
                                        Text(stringResource(teamPositionLabel(other.assignedPosition)), style = MaterialTheme.typography.bodySmall, color = LabelSecondary)
                                    }
                                }
                                HorizontalDivider(color = Separator)
                            }
                        }
                    }
                }
                if (presentation.busy) Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(Modifier.size(24.dp), color = Aqua)
                    Text(stringResource(R.string.teams_saving))
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    } else {
        DesignSystemAlert(title = stringResource(R.string.teams_remove_title, player.playerName), message = stringResource(R.string.teams_remove_body), confirmLabel = stringResource(R.string.teams_remove_confirm), onConfirm = { if (!presentation.busy) onAction(presentation.remove()) }, dismissLabel = stringResource(R.string.common_cancel), onDismiss = { if (!presentation.busy) onAction(TeamArrangementAction.DismissPlayer) }, destructive = true)
    }
}

@Composable
private fun BalanceCard(balance: Balance, teams: List<Team>, tone: BalanceTone?) {
    val color = when (tone) { BalanceTone.EVEN -> Aqua; BalanceTone.FAIR -> Floodlight; BalanceTone.UNEVEN -> RedCard; null -> Cloud }
    val label = when (tone) { BalanceTone.EVEN -> R.string.teams_even; BalanceTone.FAIR -> R.string.teams_fair; BalanceTone.UNEVEN -> R.string.teams_uneven; null -> null }
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.teams_balance, balance.percent), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.teams_average, teams.mapIndexed { i, team -> "${('A' + i)} ${team.averageLevel?.let(::formatPerformance) ?: "–"}" }.joinToString(" · ")), style = MaterialTheme.typography.bodySmall, color = LabelSecondary)
                }
                if (label != null) Text(stringResource(label), Modifier.clip(RoundedCornerShape(8.dp)).background(color).padding(horizontal = 10.dp, vertical = 4.dp), color = Midnight, style = MaterialTheme.typography.labelSmall)
            }
            LinearProgressIndicator(progress = { balance.percent.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)), color = color, trackColor = Fill)
        }
    }
}

@Composable
private fun TeamColumn(team: Team, index: Int, modifier: Modifier = Modifier, onPlayerTap: ((TeamMember) -> Unit)? = null) {
    val color = listOf(Coral, Aqua, Floodlight, Cloud)[index % 4]
    GlassCard(modifier) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.teams_team, ('A' + index).toString()), Modifier.clip(RoundedCornerShape(8.dp)).background(color).padding(horizontal = 8.dp, vertical = 4.dp), color = Midnight, style = MaterialTheme.typography.labelSmall)
                Text(team.averageLevel?.let(::formatPerformance) ?: "–", style = MaterialTheme.typography.labelMedium, color = LabelSecondary)
            }
            team.members.forEach { member ->
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).then(if (onPlayerTap != null) Modifier.clickable { onPlayerTap(member) } else Modifier), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Avatar(rosterAvatar(member.playerName, index), size = 24.dp)
                    Text(member.playerName, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(teamPositionLabel(member.assignedPosition)), style = MaterialTheme.typography.labelSmall, color = LabelSecondary, maxLines = 1)
                }
            }
        }
    }
}
