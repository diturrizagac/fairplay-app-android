package com.iturrizaga.fairplay.features.teamarrangement

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.TeamAssignment

sealed class TeamArrangementAction {
    data object Reset : TeamArrangementAction()
    data class Load(val match: Match, val isOrganizer: Boolean = true) : TeamArrangementAction()
    class Balance : TeamArrangementAction()
    // Results carry their request: a late answer must not touch the match on screen now.
    data class BalanceSuccess(val request: Balance, val match: Match) : TeamArrangementAction()
    data class BalanceFailure(val request: Balance, val error: String, val eventId: String = java.util.UUID.randomUUID().toString()) : TeamArrangementAction()
    data class SelectPlayer(val playerId: String) : TeamArrangementAction()
    data object DismissPlayer : TeamArrangementAction()
    data class BalanceConflict(val request: Balance, val match: Match) : TeamArrangementAction()
    data class PreviewLoaded(val request: SelectPlayer, val values: Map<String, Int?>) : TeamArrangementAction()
    data class SelectSwapTeam(val teamId: String) : TeamArrangementAction()
    data object ConfirmRemove : TeamArrangementAction()
    data class Change(val assignments: List<TeamAssignment> = emptyList(), val removePlayerId: String? = null) : TeamArrangementAction()
    data class ChangeSuccess(val request: Change, val match: Match, val refreshed: Boolean = false) : TeamArrangementAction()
    data class ChangeFailure(val request: Change, val code: String?, val eventId: String = java.util.UUID.randomUUID().toString()) : TeamArrangementAction()
    data object Close : TeamArrangementAction()
}
