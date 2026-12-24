package com.iturrizaga.fairplay.features.players

import com.iturrizaga.fairplay.core.models.Player

sealed class PlayerListAction {
    data object Reset : PlayerListAction()
    data object OnTask : PlayerListAction()
    data object Refresh : PlayerListAction()
    class BeginFetch : PlayerListAction()
    data class SetQuery(val query: String) : PlayerListAction()
    data class FetchSuccess(val request: BeginFetch, val players: List<Player>) : PlayerListAction()
    data class FetchFailure(val request: BeginFetch, val error: String) : PlayerListAction()
    data class PlayerSaved(val player: Player) : PlayerListAction()
    data class ShowDetail(val player: Player) : PlayerListAction()
}

sealed class PlayerDetailAction {
    data object Reset : PlayerDetailAction()
    data class Load(val player: Player) : PlayerDetailAction()
    data object Retry : PlayerDetailAction()
    class BeginFetch(val playerId: String) : PlayerDetailAction()
    data class FetchSuccess(val request: BeginFetch, val player: Player) : PlayerDetailAction()
    data class FetchFailure(val request: BeginFetch) : PlayerDetailAction()
    data object Dismiss : PlayerDetailAction()
}
