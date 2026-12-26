package com.iturrizaga.fairplay.core.models

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.iturrizaga.fairplay.R

enum class PlayerPosition(val apiValue: String, @StringRes val nameRes: Int) {
    GOALKEEPER("goalkeeper", R.string.position_goalkeeper),
    DEFENDER("defender", R.string.position_defender),
    MIDFIELDER("midfielder", R.string.position_midfielder),
    FORWARD("forward", R.string.position_forward);

    companion object {
        fun fromApi(value: String?): PlayerPosition? = entries.firstOrNull { it.apiValue == value }
    }
}

enum class MatchType(val apiValue: String, val playersPerTeam: Int, @StringRes val nameRes: Int) {
    FUTBOL_7("futbol_7", 7, R.string.match_type_f7),
    FUTBOL_11("futbol_11", 11, R.string.match_type_f11);

    companion object {
        fun fromApi(value: String): MatchType = entries.firstOrNull { it.apiValue == value } ?: FUTBOL_7
    }
}

enum class MatchStatus(val apiValue: String, @StringRes val nameRes: Int) {
    CREATED("created", R.string.match_status_created),
    READY("ready", R.string.match_status_ready),
    FINISHED("finished", R.string.match_status_finished),
    CANCELLED("cancelled", R.string.match_status_cancelled),
    UNKNOWN("", R.string.match_status_unknown);

    companion object {
        fun fromApi(value: String): MatchStatus = entries.firstOrNull { it.apiValue == value } ?: UNKNOWN
    }
}

enum class TeamResult(val apiValue: String, @StringRes val nameRes: Int) {
    WIN("win", R.string.team_result_win),
    LOSS("loss", R.string.team_result_loss),
    DRAW("draw", R.string.team_result_draw);

    companion object {
        fun fromApi(value: String?): TeamResult? = entries.firstOrNull { it.apiValue == value }
    }
}

@Composable
fun PlayerPosition.displayName(): String = stringResource(nameRes)

data class Player(
    val id: String,
    val userId: String?,
    val name: String,
    val position: PlayerPosition,
    val secondaryPosition: PlayerPosition?,
    val wins: Int,
    val losses: Int,
    val totalGames: Int,
    val goalsScored: Int,
    val performance: Double,
    val age: Int,
    val photoUrl: String? = null,
    val winRatePercent: Int = 0,
    val birthDate: Long? = null
)

data class RegisteredPlayer(
    val userId: String,
    val playerId: String,
    val name: String,
    val position: PlayerPosition,
    val secondaryPosition: PlayerPosition?,
    val performance: Double
)

data class TeamMember(
    val id: String,
    val playerId: String,
    val playerName: String,
    val assignedPosition: PlayerPosition,
    val goalsScored: Int,
    val position: PlayerPosition? = null,
    val performance: Double? = null
)

data class Team(
    val id: String,
    val name: String,
    val score: Int?,
    val result: TeamResult?,
    val members: List<TeamMember>,
    val averageLevel: Double? = null
)

data class Match(
    val id: String,
    val name: String,
    val date: Long,         // epoch millis
    val location: String,
    val matchType: MatchType,
    val numTeams: Int,
    val status: MatchStatus,
    val finishedAt: Long?,
    val maxPlayers: Int,
    val registeredCount: Int,
    val registeredPlayers: List<RegisteredPlayer> = emptyList(),
    val teams: List<Team> = emptyList(),
    val slug: String = "",
    val shareUrl: String = "",
    val spotsLeft: Int = (maxPlayers - registeredCount).coerceAtLeast(0),
    val minPlayersToArrange: Int = maxPlayers,
    val viewer: MatchViewer = MatchViewer(),
    val waitlistCount: Int = 0,
    val balance: Balance? = null,
    val payment: MatchPayment? = null
) {
    val isUpcoming: Boolean get() = status == MatchStatus.CREATED || status == MatchStatus.READY
    val isFull: Boolean get() = registeredCount >= maxPlayers
}


data class MatchViewer(val isRegistered: Boolean = false, val waitlistPosition: Int? = null, val result: TeamResult? = null)
data class Balance(val percent: Int, val label: String)
data class MatchPayment(val currency: String, val feePerPlayerCents: Int, val methods: List<PaymentMethodPublic>?, val myStatus: String?, val summary: PaymentSummary?) {
    /** The organizer can switch every method off, and then there is nowhere to pay. */
    val canPay get() = myStatus == "pending" && !methods.isNullOrEmpty()
}
data class PaymentMethodPublic(val kind: String, val phone: String, val displayName: String)
data class PaymentSummary(val courtTotalCents: Int, val collectedCents: Int, val confirmedCount: Int, val reportedCount: Int, val registeredCount: Int)
