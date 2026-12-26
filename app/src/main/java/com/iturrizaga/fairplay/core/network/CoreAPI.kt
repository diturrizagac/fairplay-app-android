package com.iturrizaga.fairplay.core.network

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchType
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.features.auth.AuthUser
import kotlinx.coroutines.flow.Flow

/** One entry of POST /matches/{id}/finish. */
data class FinishTeamInput(
    val teamId: String,
    val score: Int,
    val playerGoals: Map<String, Int>
)

interface CoreAPI {
    var token: String?
    /** Emits whenever a request sent with a token is rejected with 401. */
    val unauthorizedEvents: Flow<Unit>

    // Auth
    suspend fun fetchCurrentUser(): AuthUser
    suspend fun signup(email: String, password: String, name: String): Pair<AuthUser, String>
    suspend fun login(email: String, password: String): Pair<AuthUser, String>
    suspend fun logout()
    /** Deletes the account after re-checking [password]. Throws [APIError.InvalidPassword] on a wrong password. */
    suspend fun deleteAccount(password: String)

    // Players
    /** Returns the new player's id. */
    suspend fun createPlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long): String
    suspend fun updatePlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long?): Player
    suspend fun fetchPlayers(): List<Player>
    suspend fun getPlayer(playerId: String): Player

    // Matches
    suspend fun fetchMatches(scope: String? = null): List<Match>
    suspend fun getMatch(matchId: String): Match
    suspend fun createMatch(name: String, date: Long, location: String, matchType: MatchType, numTeams: Int): Match
    suspend fun registerForMatch(matchId: String)
    suspend fun unregisterFromMatch(matchId: String)

    // Admin: match lifecycle
    suspend fun arrangeTeams(matchId: String): Match
    suspend fun finishMatch(matchId: String, teams: List<FinishTeamInput>): Match
    /** Only works on CREATED matches; the server rejects other statuses. */
    suspend fun cancelMatch(matchId: String): Match
}

