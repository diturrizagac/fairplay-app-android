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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matches.MatchListFilter
import com.iturrizaga.fairplay.features.matches.MatchListState
import com.iturrizaga.fairplay.ui.components.ErrorText
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.LoadingState
import com.iturrizaga.fairplay.ui.components.MessageState
import com.iturrizaga.fairplay.ui.components.formatMatchDate
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Floodlight
import com.iturrizaga.fairplay.ui.theme.Midnight
import com.iturrizaga.fairplay.ui.components.SpotsProgressBar
import com.iturrizaga.fairplay.ui.components.StatusBadge
import com.iturrizaga.fairplay.ui.components.TagTone
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SecondaryGlassButton
import com.iturrizaga.fairplay.ui.components.DestructiveButton

@Composable
fun MatchListScreen(
    state: MatchListState,
    onAction: (MatchListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { onAction(MatchListAction.OnTask) }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val selectedColors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Coral,
                    selectedLabelColor = Midnight,
                    containerColor = Cloud.copy(alpha = 0.10f),
                    labelColor = Cloud
                )
                FilterChip(
                    selected = state.filter == MatchListFilter.UPCOMING,
                    onClick = { onAction(MatchListAction.SetFilter(MatchListFilter.UPCOMING)) },
                    label = { Text(stringResource(R.string.match_filter_upcoming), fontWeight = FontWeight.Bold) },
                    shape = CircleShape,
                    colors = selectedColors
                )
                FilterChip(
                    selected = state.filter == MatchListFilter.HISTORY,
                    onClick = { onAction(MatchListAction.SetFilter(MatchListFilter.HISTORY)) },
                    label = { Text(stringResource(R.string.match_filter_history), fontWeight = FontWeight.Bold) },
                    shape = CircleShape,
                    colors = selectedColors
                )
            }
            ErrorText(state.error, Modifier.padding(horizontal = 16.dp))

            val matches = state.visibleMatches
            when {
                state.isLoading && state.matches.isEmpty() -> LoadingState()
                state.error != null && state.matches.isEmpty() -> MessageState(
                    title = state.error,
                    actionLabel = stringResource(R.string.match_retry),
                    onAction = { onAction(MatchListAction.Refresh) }
                )
                matches.isEmpty() -> MessageState(
                    title = stringResource(
                        if (state.filter == MatchListFilter.UPCOMING) R.string.match_empty_title else R.string.match_history_empty_title
                    ),
                    subtitle = if (state.filter == MatchListFilter.UPCOMING) stringResource(R.string.match_empty_subtitle) else null
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(matches, key = { it.id }) { match ->
                        MatchCard(
                            match = match,
                            isRegistered = match.id in state.registeredMatchIds,
                            isAdmin = state.isAdmin,
                            onAction = onAction
                        )
                    }
                }
            }
        }
        if (state.isAdmin) {
            Button(
                onClick = { onAction(MatchListAction.ShowCreation) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 110.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Midnight),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.match_new))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.match_summon), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun MatchCard(
    match: Match,
    isRegistered: Boolean,
    isAdmin: Boolean,
    onAction: (MatchListAction) -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAction(MatchListAction.ShowRegistration(match)) }
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(match)
                Spacer(Modifier.weight(1f))
                if (match.status == MatchStatus.CREATED) {
                    Text(
                        stringResource(R.string.match_players_count, match.registeredCount, match.maxPlayers),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                match.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.4).sp
            )
            Text(
                formatMatchDate(match.date),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(match.location, style = MaterialTheme.typography.bodyMedium, color = Cloud.copy(alpha = 0.7f))
            Text(stringResource(match.matchType.nameRes), style = MaterialTheme.typography.bodySmall)
            if (match.status == MatchStatus.CREATED) {
                SpotsProgressBar(occupied = match.registeredCount, capacity = match.maxPlayers)
            }
            match.teams.takeIf { match.status == MatchStatus.FINISHED }?.let { teams ->
                Text(
                    teams.joinToString("  ·  ") { "${it.name} ${it.score ?: 0}" },
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 4.dp)) {
                PlayerActions(match, isRegistered, onAction)
                if (isAdmin) AdminActions(match, onAction)
            }
        }
    }
}

@Composable
private fun StatusPill(match: Match) {
    val tone = when {
        match.status == MatchStatus.CREATED && match.isFull -> TagTone.CLOUD
        match.status == MatchStatus.CREATED -> if (match.registeredCount > 0) TagTone.AQUA else TagTone.CORAL
        match.status == MatchStatus.READY -> TagTone.FLOODLIGHT
        else -> TagTone.GLASS
    }
    val label = if (match.status == MatchStatus.CREATED && match.isFull) {
        stringResource(R.string.match_full)
    } else {
        stringResource(match.status.nameRes)
    }
    StatusBadge(text = label.uppercase(), tone = tone)
}

@Composable
private fun PlayerActions(match: Match, isRegistered: Boolean, onAction: (MatchListAction) -> Unit) {
    if (match.status != MatchStatus.CREATED) return
    when {
        isRegistered -> SecondaryGlassButton(
            text = stringResource(R.string.match_unregister),
            onClick = { onAction(MatchListAction.Unregister(match.id)) },
            icon = Icons.Filled.Check,
            modifier = Modifier.fillMaxWidth()
        )
        match.isFull -> Text(
            stringResource(R.string.match_full),
            color = Cloud,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        )
        else -> PrimaryButton(
            text = stringResource(R.string.match_register),
            onClick = { onAction(MatchListAction.ShowRegistration(match)) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AdminActions(match: Match, onAction: (MatchListAction) -> Unit) {
    when (match.status) {
        MatchStatus.CREATED -> {
            if (match.isFull) {
                SecondaryGlassButton(
                    text = stringResource(R.string.match_arrange_teams),
                    onClick = { onAction(MatchListAction.ShowArrangement(match)) },
                    icon = Icons.Filled.Groups,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            DestructiveButton(
                text = stringResource(R.string.match_cancel),
                onClick = { onAction(MatchListAction.CancelMatch(match.id)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        MatchStatus.READY -> {
            SecondaryGlassButton(
                text = stringResource(R.string.match_view_teams),
                onClick = { onAction(MatchListAction.ShowArrangement(match)) },
                icon = Icons.Filled.Groups,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryGlassButton(
                text = stringResource(R.string.match_enter_result),
                onClick = { onAction(MatchListAction.ShowFinish(match)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        MatchStatus.FINISHED -> Unit
    }
}
