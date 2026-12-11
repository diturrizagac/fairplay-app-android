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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationState
import com.iturrizaga.fairplay.ui.components.DetailScaffold
import com.iturrizaga.fairplay.ui.components.ErrorText
import com.iturrizaga.fairplay.ui.components.StatusChip
import com.iturrizaga.fairplay.ui.components.formatMatchDate
import com.iturrizaga.fairplay.ui.components.formatPerformance
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SecondaryGlassButton
import com.iturrizaga.fairplay.ui.components.SectionHeader
import com.iturrizaga.fairplay.ui.components.SpotsProgressBar
import com.iturrizaga.fairplay.ui.components.StatRow
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.RedCard

@Composable
fun MatchRegistrationScreen(
    state: MatchRegistrationState,
    isRegistered: Boolean,
    onAction: (MatchRegistrationAction) -> Unit
) {
    val match = state.match ?: return
    DetailScaffold(title = match.name, onBack = { onAction(MatchRegistrationAction.Cancel) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusChip(match.status)
            Text(formatMatchDate(match.date), style = MaterialTheme.typography.headlineSmall, color = Cloud)
            GlassCard(Modifier.fillMaxWidth()) {
                Column {
                    StatRow(stringResource(R.string.match_creation_location_section), match.location)
                    StatRow(stringResource(R.string.match_creation_type_section), stringResource(match.matchType.nameRes))
                    StatRow(
                        stringResource(R.string.match_creation_players_section),
                        "${match.registeredCount}/${match.maxPlayers}",
                        showDivider = false
                    )
                }
            }
            SpotsProgressBar(occupied = match.registeredCount, capacity = match.maxPlayers)

            SectionHeader(stringResource(R.string.match_registration_roster, match.registeredCount, match.maxPlayers))
            if (match.registeredPlayers.isNotEmpty()) {
                GlassCard(Modifier.fillMaxWidth()) {
                    Column {
                        match.registeredPlayers.forEachIndexed { index, player ->
                            StatRow(
                                label = player.name,
                                value = "${player.position.displayName()} · ${formatPerformance(player.performance)}",
                                showDivider = index < match.registeredPlayers.lastIndex
                            )
                        }
                    }
                }
            }

            when {
                isRegistered -> Text(stringResource(R.string.match_registration_already), color = Aqua)
                match.status != MatchStatus.CREATED -> Text(stringResource(R.string.match_registration_closed), color = Cloud.copy(alpha = 0.62f))
                match.isFull -> Text(stringResource(R.string.match_full), color = RedCard)
                else -> {
                    Text(
                        stringResource(R.string.match_registration_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Cloud.copy(alpha = 0.62f)
                    )
                    state.error?.let { InlineErrorBanner(title = it) }
                    PrimaryButton(
                        text = stringResource(R.string.match_registration_confirm),
                        onClick = { onAction(MatchRegistrationAction.Confirm) },
                        loading = state.isConfirming,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecondaryGlassButton(
                        text = stringResource(R.string.match_registration_cancel),
                        onClick = { onAction(MatchRegistrationAction.Cancel) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
