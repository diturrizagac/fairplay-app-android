package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.Team
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementAction
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementState
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.DetailScaffold
import com.iturrizaga.fairplay.ui.components.ErrorText
import com.iturrizaga.fairplay.ui.components.EmptyState
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SecondaryGlassButton
import com.iturrizaga.fairplay.ui.components.StatRow
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color

@Composable
fun TeamArrangementScreen(state: TeamArrangementState, onAction: (TeamArrangementAction) -> Unit) {
    val match = state.match ?: return
    DetailScaffold(title = match.name, onBack = { onAction(TeamArrangementAction.Close) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(match.name, style = MaterialTheme.typography.headlineMedium, color = Cloud)
            if (match.teams.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.team_arrangement_empty),
                    icon = Icons.Outlined.Shuffle,
                    subtitle = if (!match.isFull) {
                        stringResource(R.string.team_arrangement_needs_players, match.registeredCount, match.maxPlayers)
                    } else {
                        null
                    }
                )
            }
            match.teams.forEach { TeamCard(it) }
            state.error?.let { InlineErrorBanner(title = it) }
            if (canArrangeTeams(match.status)) {
                PrimaryButton(
                    text = stringResource(if (match.teams.isEmpty()) R.string.team_arrangement_balance else R.string.team_arrangement_rebalance),
                    onClick = { onAction(TeamArrangementAction.Balance) },
                    enabled = match.isFull,
                    loading = state.isBalancing,
                    icon = Icons.Outlined.Shuffle,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            SecondaryGlassButton(
                text = stringResource(R.string.team_arrangement_done),
                onClick = { onAction(TeamArrangementAction.Close) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TeamCard(team: Team) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column {
            Text(
                team.name,
                modifier = Modifier.padding(ConvocadosSpacing.Medium),
                style = MaterialTheme.typography.titleMedium,
                color = Cloud
            )
            team.members.forEach { member ->
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                StatRow(
                    label = member.playerName,
                    value = member.assignedPosition.displayName(),
                    showDivider = false
                )
            }
        }
    }
}

internal fun canArrangeTeams(status: MatchStatus): Boolean =
    status == MatchStatus.CREATED || status == MatchStatus.READY
