package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.features.players.*
import com.iturrizaga.fairplay.ui.components.*
import com.iturrizaga.fairplay.ui.theme.*

@Composable
fun PlayerListScreen(state: PlayerListState, onAction: (PlayerListAction) -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(Unit) { onAction(PlayerListAction.OnTask) }
    val results = remember(state.players, state.query) { filteredPlayers(state.players, state.query) }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        if (state.error != null && state.loaded) {
            Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                InlineErrorBanner(title = stringResource(R.string.players_offline), message = stringResource(R.string.players_cached), onRetry = { onAction(PlayerListAction.Refresh) })
            }
            Spacer(Modifier.height(12.dp))
        }
        if (state.error == null || state.loaded) {
            GlassTextField(value = state.query, onValueChange = { onAction(PlayerListAction.SetQuery(it)) },
                label = stringResource(R.string.players_search), leadingIcon = Icons.Outlined.Search,
                modifier = Modifier.fillMaxWidth(), trailingIcon = if (state.query.isNotEmpty()) {{
                    IconButton(onClick = { onAction(PlayerListAction.SetQuery("")) }) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.players_clear_search))
                    }
                }} else null)
            Spacer(Modifier.height(8.dp))
        }
        when (playerListContent(state, results)) {
            PlayerListContent.LOADING -> MaterialSurface(Modifier.fillMaxWidth()) { Column { repeat(6) { ListRowSkeleton() } } }
            PlayerListContent.ERROR -> Box(Modifier.fillMaxSize().semantics { liveRegion = LiveRegionMode.Polite }, contentAlignment = Alignment.Center) {
                MessageState(title = stringResource(R.string.players_load_error), subtitle = stringResource(R.string.players_retry_detail), actionLabel = stringResource(R.string.players_retry), onAction = { onAction(PlayerListAction.Refresh) }, isError = true)
            }
            PlayerListContent.EMPTY -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.players_empty)) }
            PlayerListContent.NO_RESULTS -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.players_no_results, state.query), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.players_try_another), color = Cloud.copy(alpha = .7f))
                }
            }
            PlayerListContent.LIST -> MaterialSurface(Modifier.fillMaxWidth()) {
                LazyColumn { itemsIndexed(results, key = { _, player -> player.id }) { index, player ->
                    Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { onAction(PlayerListAction.ShowDetail(player)) }.heightIn(min = 62.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Avatar(rosterAvatar(player.name, index), size = 38.dp)
                        Column {
                            Text(player.name, style = MaterialTheme.typography.titleSmall)
                            Text(stringResource(R.string.players_position_level, stringResource(positionShortLabel(player.position)), playerLevel(player)), style = MaterialTheme.typography.bodySmall, color = Cloud.copy(alpha = .7f))
                        }
                    }
                    if (index < results.lastIndex) HorizontalDivider(color = Cloud.copy(alpha = .15f))
                } }
            }
        }
    }
}
