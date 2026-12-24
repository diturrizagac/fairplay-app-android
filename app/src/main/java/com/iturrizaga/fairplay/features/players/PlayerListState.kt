package com.iturrizaga.fairplay.features.players

import com.iturrizaga.fairplay.core.models.Player

data class PlayerListState(
    val players: List<Player> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val loaded: Boolean = false,
    val pending: PlayerListAction.BeginFetch? = null,
    val query: String = ""
)

data class PlayerDetailState(
    val player: Player? = null,
    val pending: PlayerDetailAction.BeginFetch? = null,
    val isLoading: Boolean = false,
    val error: Boolean = false
)
