package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.ui.components.Avatar
import com.iturrizaga.fairplay.ui.components.AvatarData
import com.iturrizaga.fairplay.ui.components.DetailScaffold
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.GlassTag
import com.iturrizaga.fairplay.ui.components.SectionHeader
import com.iturrizaga.fairplay.ui.components.StatRow
import com.iturrizaga.fairplay.ui.components.TagTone
import com.iturrizaga.fairplay.ui.components.formatPerformance
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral

@Composable
fun PlayerDetailScreen(player: Player?, onBack: () -> Unit) {
    if (player == null) return
    DetailScaffold(title = player.name, onBack = onBack) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(ConvocadosSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XLarge)
        ) {
            PlayerHeader(player)
            PlayerStats(player)
        }
    }
}

@Composable
private fun PlayerHeader(player: Player) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = ConvocadosSpacing.XLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
        ) {
            Avatar(AvatarData(initials(player.name), Coral), size = 96.dp)
            Text(player.name, style = MaterialTheme.typography.headlineMedium, color = Cloud, textAlign = TextAlign.Center)
            GlassTag(player.position.displayName(), tone = TagTone.CORAL)
            Text(formatPerformance(player.performance), style = MaterialTheme.typography.displaySmall, color = Coral)
            SectionHeader(stringResource(R.string.player_performance))
        }
    }
}

internal fun initials(name: String): String =
    name.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.take(1) }.uppercase()

@Composable
fun PlayerStats(player: Player, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
        SectionHeader(stringResource(R.string.player_stats_section))
        GlassCard(Modifier.fillMaxWidth()) {
            Column {
                StatRow(stringResource(R.string.player_position_label), player.position.displayName())
                player.secondaryPosition?.let {
                    StatRow(stringResource(R.string.player_secondary_position), it.displayName())
                }
                StatRow(stringResource(R.string.player_performance), formatPerformance(player.performance))
                StatRow(stringResource(R.string.player_games), player.totalGames.toString())
                StatRow(stringResource(R.string.player_wins), player.wins.toString())
                StatRow(stringResource(R.string.player_losses), player.losses.toString())
                StatRow(stringResource(R.string.player_goals), player.goalsScored.toString())
                StatRow(stringResource(R.string.player_age), player.age.toString(), showDivider = false)
            }
        }
    }
}
