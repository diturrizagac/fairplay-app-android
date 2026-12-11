package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.features.players.PlayerListAction
import com.iturrizaga.fairplay.features.players.PlayerListState
import com.iturrizaga.fairplay.ui.components.Avatar
import com.iturrizaga.fairplay.ui.components.AvatarData
import com.iturrizaga.fairplay.ui.components.EmptyState
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.GlassTag
import com.iturrizaga.fairplay.ui.components.LoadingState
import com.iturrizaga.fairplay.ui.components.MessageState
import com.iturrizaga.fairplay.ui.components.formatPerformance
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral

@Composable
fun PlayerListScreen(
    state: PlayerListState,
    onAction: (PlayerListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { onAction(PlayerListAction.OnTask) }

    when {
        state.isLoading && state.players.isEmpty() -> LoadingState(modifier)
        state.error != null && state.players.isEmpty() -> MessageState(
            title = state.error,
            modifier = modifier,
            actionLabel = stringResource(R.string.player_retry),
            onAction = { onAction(PlayerListAction.Refresh) }
        )
        state.players.isEmpty() -> EmptyState(
            title = stringResource(R.string.player_empty),
            icon = Icons.Outlined.Groups,
            modifier = modifier.fillMaxSize().padding(top = ConvocadosSpacing.XxLarge)
        )
        // Players come sorted by performance, so the index is the ranking.
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(ConvocadosSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
        ) {
            itemsIndexed(state.players, key = { _, player -> player.id }) { index, player ->
                GlassCard(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onAction(PlayerListAction.ShowDetail(player)) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
                    ) {
                        Text(
                            "${index + 1}",
                            modifier = Modifier.widthIn(min = 28.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = Cloud.copy(alpha = 0.62f)
                        )
                        Avatar(AvatarData(initials(player.name), Coral), size = 48.dp)
                        Column(Modifier.weight(1f)) {
                            Text(player.name, style = MaterialTheme.typography.titleMedium, color = Cloud, maxLines = 1)
                            Text(
                                player.position.displayName(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Cloud.copy(alpha = 0.62f)
                            )
                        }
                        GlassTag(formatPerformance(player.performance))
                    }
                }
            }
        }
    }
}
