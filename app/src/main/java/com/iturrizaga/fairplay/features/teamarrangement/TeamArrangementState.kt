package com.iturrizaga.fairplay.features.teamarrangement

import androidx.annotation.StringRes
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.models.Team
import com.iturrizaga.fairplay.core.models.TeamAssignment
import com.iturrizaga.fairplay.core.models.TeamMember
import com.iturrizaga.fairplay.ui.components.formatPerformance

data class TeamArrangementState(
    val match: Match? = null,
    val isOrganizer: Boolean = true,
    val isBalancing: Boolean = false,
    val error: String? = null,
    val errorEventId: String? = null,
    val balanceRequest: TeamArrangementAction.Balance? = null,
    val selectedPlayerId: String? = null,
    val selectionRequest: TeamArrangementAction.SelectPlayer? = null,
    val swapTeamId: String? = null,
    val confirmingRemove: Boolean = false,
    val previews: Map<String, Int?>? = null,
    val changeRequest: TeamArrangementAction.Change? = null,
    val failedChange: TeamArrangementAction.Change? = null,
    val changeError: String? = null,
    val changeErrorEventId: String? = null,
    val refreshed: Boolean = false
)

private val TeamArrangementState.canArrange: Boolean
    get() = isOrganizer && (match?.status == MatchStatus.CREATED || match?.status == MatchStatus.READY)

val TeamArrangementState.canBalance: Boolean
    get() = canArrange && match != null && match.registeredCount >= match.minPlayersToArrange

enum class BalanceTone { EVEN, FAIR, UNEVEN }
data class TeamsPresentation(
    val hasTeams: Boolean,
    val canBuild: Boolean,
    val showActions: Boolean,
    val canEditPlayers: Boolean,
    val canLeave: Boolean,
    val showNotEnough: Boolean,
    val tone: BalanceTone?,
    @StringRes val toneLabel: Int?,
    val averages: String,
    @StringRes val errorTitle: Int?
)
fun teamLetter(index: Int): String = ('A' + index).toString()

fun presentTeams(state: TeamArrangementState): TeamsPresentation = TeamsPresentation(
    hasTeams = state.match?.teams?.isNotEmpty() == true,
    canBuild = state.canBalance && !state.isBalancing,
    showActions = state.canArrange,
    canEditPlayers = state.isOrganizer && state.match?.status == MatchStatus.READY && !state.isBalancing,
    canLeave = !state.isBalancing,
    showNotEnough = state.canArrange && !state.canBalance,
    tone = when (state.match?.balance?.label) {
        "even" -> BalanceTone.EVEN
        "fair" -> BalanceTone.FAIR
        "uneven" -> BalanceTone.UNEVEN
        else -> null
    },
    toneLabel = when (state.match?.balance?.label) {
        "even" -> R.string.teams_even
        "fair" -> R.string.teams_fair
        "uneven" -> R.string.teams_uneven
        else -> null
    },
    averages = state.match?.teams.orEmpty().mapIndexed { index, team ->
        "${teamLetter(index)} ${team.averageLevel?.let(::formatPerformance) ?: "–"}"
    }.joinToString(" · "),
    errorTitle = state.error?.let { if (it == "NETWORK") R.string.teams_no_connection else R.string.teams_build_failed }
)

@StringRes
fun teamPositionLabel(position: PlayerPosition): Int = when (position) {
    PlayerPosition.GOALKEEPER -> R.string.teams_position_goalkeeper
    PlayerPosition.DEFENDER -> R.string.teams_position_defender
    PlayerPosition.MIDFIELDER -> R.string.teams_position_midfielder
    PlayerPosition.FORWARD -> R.string.teams_position_forward
}

data class PlayerActionsPresentation(
    val player: TeamMember,
    val source: Team,
    val targets: List<Team>,
    val swapTarget: Team?,
    val teams: List<Team>,
    val busy: Boolean,
    @StringRes val swapLabel: Int,
    @StringRes val errorLabel: Int,
    @StringRes val errorMessage: Int?,
    val canRetry: Boolean
) {
    fun letter(team: Team): String = teamLetter(teams.indexOf(team))
    fun move(target: Team) = TeamArrangementAction.Change(listOf(TeamAssignment(player.playerId, target.id)))
    fun swap(target: Team, other: TeamMember) = TeamArrangementAction.Change(
        listOf(TeamAssignment(player.playerId, target.id), TeamAssignment(other.playerId, source.id))
    )
    fun remove() = TeamArrangementAction.Change(removePlayerId = player.playerId)
}

fun presentPlayerActions(state: TeamArrangementState): PlayerActionsPresentation? {
    val teams = state.match?.teams ?: return null
    val source = teams.firstOrNull { team -> team.members.any { it.playerId == state.selectedPlayerId } } ?: return null
    val targets = teams.filter { it.id != source.id }
    val emptyTeam = state.changeError == "TEAM_WOULD_BE_EMPTY"
    return PlayerActionsPresentation(
        player = source.members.first { it.playerId == state.selectedPlayerId },
        source = source,
        targets = targets,
        swapTarget = targets.firstOrNull { it.id == state.swapTeamId },
        teams = teams,
        busy = state.changeRequest != null,
        swapLabel = if (targets.size == 1) R.string.teams_swap else R.string.teams_swap_team,
        errorLabel = when {
            emptyTeam -> R.string.teams_empty
            state.changeError == "NETWORK" -> R.string.teams_no_connection
            else -> R.string.teams_change_failed
        },
        errorMessage = if (emptyTeam) null else R.string.teams_try_again,
        canRetry = !emptyTeam
    )
}
