package com.iturrizaga.fairplay.features.players

import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.models.Player
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt

private fun searchKey(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)

fun filteredPlayers(players: List<Player>, query: String): List<Player> {
    val key = searchKey(query.trim())
    return players.filter { searchKey(it.name).contains(key) }
}

fun playerLevel(player: Player): Int = player.performance.roundToInt()

fun positionShortLabel(position: PlayerPosition): Int = when (position) {
    PlayerPosition.GOALKEEPER -> R.string.players_position_goalkeeper
    PlayerPosition.DEFENDER -> R.string.players_position_defender
    PlayerPosition.MIDFIELDER -> R.string.players_position_midfielder
    PlayerPosition.FORWARD -> R.string.players_position_forward
}

enum class PlayerListContent { LOADING, ERROR, EMPTY, NO_RESULTS, LIST }
fun playerListContent(state: PlayerListState, results: List<Player>): PlayerListContent = when {
    state.isLoading && !state.loaded -> PlayerListContent.LOADING
    state.error != null && !state.loaded -> PlayerListContent.ERROR
    state.loaded && state.players.isEmpty() -> PlayerListContent.EMPTY
    state.loaded && results.isEmpty() -> PlayerListContent.NO_RESULTS
    else -> PlayerListContent.LIST
}
