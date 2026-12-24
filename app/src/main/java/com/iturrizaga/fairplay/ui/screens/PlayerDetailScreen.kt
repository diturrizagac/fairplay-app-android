package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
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
import com.iturrizaga.fairplay.ui.components.MaterialSurface
import com.iturrizaga.fairplay.ui.components.StatItem
import com.iturrizaga.fairplay.features.players.playerLevel
import com.iturrizaga.fairplay.features.players.PlayerDetailAction
import com.iturrizaga.fairplay.features.players.PlayerDetailState
import com.iturrizaga.fairplay.ui.components.MessageState
import com.iturrizaga.fairplay.ui.components.Skeleton
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.components.DetailScaffold
import com.iturrizaga.fairplay.ui.components.GlassTag
import com.iturrizaga.fairplay.ui.components.TagTone
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral

@Composable
fun PlayerDetailScreen(state: PlayerDetailState, onAction: (PlayerDetailAction) -> Unit, onBack: () -> Unit) {
    val player = state.player ?: return
    DetailScaffold(title = stringResource(R.string.players_detail_title), onBack = onBack) { padding ->
        if (state.error) {
            Box(Modifier.padding(padding).fillMaxSize().semantics { liveRegion = LiveRegionMode.Polite }) {
                MessageState(title = stringResource(R.string.players_detail_load_error), subtitle = stringResource(R.string.players_retry_detail), actionLabel = stringResource(R.string.players_retry), onAction = { onAction(PlayerDetailAction.Retry) }, isError = true)
            }
        } else Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Avatar(AvatarData(initials(player.name), Aqua), size = 96.dp)
            if (state.isLoading) Skeleton(Modifier.size(width = 150.dp, height = 28.dp)) else Text(player.name, style = MaterialTheme.typography.headlineMedium, color = Cloud, textAlign = TextAlign.Center)
            val positions = listOfNotNull(player.position.displayName(), player.secondaryPosition?.displayName(), stringResource(R.string.players_age_years, player.age))
            Text(positions.joinToString(" · "), color = Cloud.copy(alpha = .7f), textAlign = TextAlign.Center)
            if (!state.isLoading) GlassTag(stringResource(R.string.players_level, playerLevel(player)), tone = TagTone.CORAL)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerStatTile(stringResource(R.string.players_stat_matches), if (state.isLoading) "" else player.totalGames.toString(), Modifier.weight(1f))
                PlayerStatTile(stringResource(R.string.players_stat_goals), if (state.isLoading) "" else player.goalsScored.toString(), Modifier.weight(1f))
                PlayerStatTile(stringResource(R.string.players_stat_wins), if (state.isLoading) "" else stringResource(R.string.players_win_percent, player.winRatePercent), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PlayerStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    MaterialSurface(modifier.height(74.dp)) {
        StatItem(label, value, Modifier.align(Alignment.Center))
    }
}

internal fun initials(name: String): String =
    name.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.take(1) }.uppercase()
