package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.TeamResult
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matches.MatchListFilter
import com.iturrizaga.fairplay.features.matches.MatchListState
import com.iturrizaga.fairplay.ui.components.AvatarData
import com.iturrizaga.fairplay.ui.components.AvatarStack
import com.iturrizaga.fairplay.ui.components.CreateMatchFab
import com.iturrizaga.fairplay.ui.components.EmptyState
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.GlassSegmentedControl
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.MatchScore
import com.iturrizaga.fairplay.ui.components.MessageState
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SpotsProgressBar
import com.iturrizaga.fairplay.ui.components.StatusBadge
import com.iturrizaga.fairplay.ui.components.TagTone
import com.iturrizaga.fairplay.ui.components.formatCallDate
import com.iturrizaga.fairplay.ui.components.rosterAvatar
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.RedCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchListScreen(
    state: MatchListState,
    onAction: (MatchListAction) -> Unit,
    modifier: Modifier = Modifier,
    userName: String? = null,
    playerId: String? = null
) {
    LaunchedEffect(Unit) { onAction(MatchListAction.OnTask) }

    val upcoming = state.filter == MatchListFilter.UPCOMING
    val matches = state.visibleMatches
    val highlight = matches.firstOrNull { upcoming && it.status == MatchStatus.CREATED && !it.isFull }
    val showFab = state.isAdmin && upcoming
    val create = { onAction(MatchListAction.ShowCreation) }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.padding(
                    horizontal = ConvocadosSpacing.XLarge,
                    vertical = ConvocadosSpacing.Small
                ),
                verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
            ) {
                val firstName = userName?.trim()?.substringBefore(' ').orEmpty()
                Text(
                    text = if (firstName.isEmpty()) stringResource(R.string.ds_tab_matches)
                    else stringResource(R.string.matches_greeting, firstName),
                    style = MaterialTheme.typography.headlineLarge
                )
                GlassSegmentedControl(
                    labels = listOf(
                        stringResource(R.string.match_filter_upcoming),
                        stringResource(R.string.match_filter_history)
                    ),
                    selectedIndex = state.filter.ordinal,
                    onSegmentSelected = { onAction(MatchListAction.SetFilter(MatchListFilter.entries[it])) }
                )
            }
            PullToRefreshBox(
                isRefreshing = state.isLoading && state.matches.isNotEmpty(),
                onRefresh = { onAction(MatchListAction.Refresh) },
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                when {
                    state.isLoading && state.matches.isEmpty() -> MatchListSkeleton()
                    state.error != null && matches.isEmpty() -> MessageState(
                        title = stringResource(R.string.matches_load_failure),
                        actionLabel = stringResource(R.string.match_retry),
                        onAction = { onAction(MatchListAction.Refresh) },
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                    matches.isEmpty() -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = if (showFab) 70.dp else ConvocadosSpacing.Small)
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        val showCreate = upcoming && state.isAdmin
                        EmptyState(
                            title = stringResource(
                                when {
                                    !upcoming -> R.string.matches_empty_history
                                    showCreate -> R.string.matches_empty_admin
                                    else -> R.string.matches_empty_player
                                }
                            ),
                            subtitle = if (showCreate) stringResource(R.string.matches_empty_admin_detail) else null,
                            icon = Icons.Outlined.SportsSoccer,
                            subtitleColor = Cloud.copy(alpha = 0.78f),
                            action = if (showCreate) {
                                { PrimaryButton(stringResource(R.string.matches_create_call), create) }
                            } else null
                        )
                    }
                    else -> LazyColumn(
                        contentPadding = PaddingValues(
                            start = ConvocadosSpacing.XLarge,
                            end = ConvocadosSpacing.XLarge,
                            top = ConvocadosSpacing.XSmall,
                            bottom = if (showFab) 80.dp else ConvocadosSpacing.Medium
                        ),
                        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
                    ) {
                        state.error?.let { error -> item { InlineErrorBanner(title = error) } }
                        if (highlight != null) {
                            item(key = highlight.id) {
                                HighlightedMatch(
                                    match = highlight,
                                    isRegistered = highlight.id in state.registeredMatchIds,
                                    isAdmin = state.isAdmin,
                                    onAction = onAction
                                )
                            }
                        }
                        items(matches.filter { it.id != highlight?.id }, key = { it.id }) { match ->
                            if (upcoming) UpcomingMatchCard(match, state.isAdmin, onAction)
                            else HistoryMatchCard(match, playerId, onAction)
                        }
                    }
                }
            }
        }
        if (showFab) {
            CreateMatchFab(
                onClick = create,
                modifier = Modifier.align(Alignment.BottomEnd)
                    .padding(end = ConvocadosSpacing.XLarge, bottom = ConvocadosSpacing.Small)
            )
        }
    }
}

@Composable
private fun HighlightedMatch(
    match: Match,
    isRegistered: Boolean,
    isAdmin: Boolean,
    onAction: (MatchListAction) -> Unit
) {
    val open = { onAction(MatchListAction.ShowRegistration(match)) }
    val spots = stringResource(R.string.matches_spots_ratio, match.registeredCount, match.maxPlayers)
    GlassCard(Modifier.fillMaxWidth().clickable(onClick = open)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    StatusBadge(stringResource(R.string.matches_open_call), TagTone.CORAL)
                }
                StatusBadge(stringResource(R.string.matches_spots_left, match.maxPlayers - match.registeredCount), TagTone.FLOODLIGHT)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(formatCallDate(match.date), style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
                if (isAdmin) MatchActions(match, onAction)
            }
            Text(
                stringResource(R.string.matches_match_metadata, match.location, stringResource(match.matchType.nameRes)),
                color = Cloud.copy(alpha = 0.78f),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val avatars = match.registeredPlayers.take(4).mapIndexed { index, player ->
                    rosterAvatar(player.name, index)
                }
                val remaining = match.registeredCount - avatars.size
                val overflow = if (remaining > 0) {
                    listOf(
                        AvatarData(
                            stringResource(R.string.matches_avatar_overflow, remaining),
                            Cloud,
                            stringResource(R.string.matches_avatar_overflow_description, remaining)
                        )
                    )
                } else emptyList()
                AvatarStack(avatars + overflow)
                Text(spots, style = MaterialTheme.typography.titleMedium)
            }
            SpotsProgressBar(match.registeredCount, match.maxPlayers)
            PrimaryButton(
                text = stringResource(if (isRegistered) R.string.matches_already_registered else R.string.matches_join),
                onClick = open,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun UpcomingMatchCard(match: Match, isAdmin: Boolean, onAction: (MatchListAction) -> Unit) {
    GlassCard(
        Modifier.fillMaxWidth().clickable { onAction(MatchListAction.ShowRegistration(match)) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxSmall)) {
                Text(formatCallDate(match.date), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.matches_match_metadata, match.location, stringResource(match.matchType.nameRes)),
                    color = Cloud.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            val (label, tone) = when {
                match.status == MatchStatus.READY -> R.string.match_status_ready to TagTone.FLOODLIGHT
                match.isFull -> R.string.matches_full to TagTone.CLOUD
                else -> R.string.matches_open to TagTone.AQUA
            }
            StatusBadge(stringResource(label), tone, Modifier.widthIn(max = 110.dp))
            if (isAdmin) MatchActions(match, onAction)
        }
    }
}

@Composable
private fun HistoryMatchCard(match: Match, playerId: String?, onAction: (MatchListAction) -> Unit) {
    val result = playerId?.let { id ->
        match.teams.firstOrNull { team -> team.members.any { it.playerId == id } }?.result
    }
    GlassCard(
        Modifier.fillMaxWidth().clickable { onAction(MatchListAction.ShowRegistration(match)) }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxSmall)) {
                    Text(formatCallDate(match.date, includeTime = false), style = MaterialTheme.typography.titleLarge)
                    Text(match.location, color = Cloud.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium)
                }
                val outcome = when (result) {
                    TeamResult.WIN -> R.string.matches_win to TagTone.AQUA
                    TeamResult.DRAW -> R.string.matches_draw to TagTone.FLOODLIGHT
                    TeamResult.LOSS -> R.string.matches_loss to TagTone.ERROR
                    null -> null
                }
                outcome?.let { (label, tone) -> StatusBadge(stringResource(label), tone) }
            }
            MatchScore(match.teams)
        }
    }
}

@Composable
private fun MatchActions(match: Match, onAction: (MatchListAction) -> Unit) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { menuOpen = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.matches_actions))
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            if (match.status == MatchStatus.READY || match.isFull) {
                DropdownMenuItem(
                    text = {
                        Text(stringResource(if (match.status == MatchStatus.READY) R.string.match_view_teams else R.string.match_arrange_teams))
                    },
                    onClick = {
                        menuOpen = false
                        onAction(MatchListAction.ShowArrangement(match))
                    }
                )
            }
            if (match.status == MatchStatus.READY) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.match_enter_result)) },
                    onClick = {
                        menuOpen = false
                        onAction(MatchListAction.ShowFinish(match))
                    }
                )
            } else {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.match_cancel), color = RedCard) },
                    onClick = {
                        menuOpen = false
                        onAction(MatchListAction.CancelMatch(match.id))
                    }
                )
            }
        }
    }
}

@Composable
private fun MatchListSkeleton() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = ConvocadosSpacing.XLarge),
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
    ) {
        repeat(3) { index ->
            GlassCard(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
                    verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
                ) {
                    Box(Modifier.fillMaxWidth(0.56f).height(ConvocadosSpacing.Large)
                        .clip(ConvocadosShapes.Tag).background(Cloud.copy(alpha = 0.20f)))
                    Box(Modifier.fillMaxWidth(0.82f).height(ConvocadosSpacing.Small)
                        .clip(ConvocadosShapes.Tag).background(Cloud.copy(alpha = 0.12f)))
                    if (index == 0) Spacer(Modifier.height(ConvocadosSpacing.XxLarge))
                }
            }
        }
    }
}
