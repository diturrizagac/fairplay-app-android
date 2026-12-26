package com.iturrizaga.fairplay.support

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.MatchType
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.models.RegisteredPlayer
import com.iturrizaga.fairplay.core.models.Team
import com.iturrizaga.fairplay.core.models.TeamMember
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.FinishTeamInput
import com.iturrizaga.fairplay.core.session.SessionStore
import com.iturrizaga.fairplay.features.auth.AuthUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class FakeSessionStore(var token: String? = null) : SessionStore {
    override fun loadToken(): String? = token
    override fun save(token: String) { this.token = token }
    override fun clear() { token = null }
}

class FakeAPIClient private constructor(private val core: FakeCoreAPI, val teamsAPI: FakeTeamsAPI) : APIClient,
    com.iturrizaga.fairplay.core.network.CoreAPI by core,
    com.iturrizaga.fairplay.core.network.passwordrecovery.PasswordRecoveryAPI by FakePasswordRecoveryAPI(),
    com.iturrizaga.fairplay.core.network.matchlink.MatchLinkAPI by FakeMatchLinkAPI(),
    com.iturrizaga.fairplay.core.network.teams.TeamsAPI by teamsAPI,
    com.iturrizaga.fairplay.core.network.payments.PaymentsAPI by FakePaymentsAPI(),
    com.iturrizaga.fairplay.core.network.waitlist.WaitlistAPI by FakeWaitlistAPI(),
    com.iturrizaga.fairplay.core.network.config.ConfigAPI by FakeConfigAPI() {
    constructor() : this(FakeCoreAPI(), FakeTeamsAPI())
    var currentUserResult: Result<AuthUser>
        get() = core.currentUserResult
        set(value) { core.currentUserResult = value }
    var getMatchResult: Result<Match>
        get() = core.getMatchResult
        set(value) { core.getMatchResult = value }
    var logoutCalled: Boolean
        get() = core.logoutCalled
        set(value) { core.logoutCalled = value }
    var deleteAccountResult: Result<Unit>
        get() = core.deleteAccountResult
        set(value) { core.deleteAccountResult = value }
    var updatePlayerResult: Result<Player>
        get() = core.updatePlayerResult
        set(value) { core.updatePlayerResult = value }
    val playerUpdates: List<Triple<PlayerPosition, PlayerPosition?, Long?>> get() = core.playerUpdates
    var deletedWithPassword: String?
        get() = core.deletedWithPassword
        set(value) { core.deletedWithPassword = value }
    var unregisteredMatchId: String?
        get() = core.unregisteredMatchId
        set(value) { core.unregisteredMatchId = value }
    var cancelledMatchId: String?
        get() = core.cancelledMatchId
        set(value) { core.cancelledMatchId = value }
    var cancelMatchResult: Result<Match>
        get() = core.cancelMatchResult
        set(value) { core.cancelMatchResult = value }
    var arrangeTeamsResult: Result<Match>
        get() = core.arrangeTeamsResult
        set(value) { core.arrangeTeamsResult = value }
    val arrangedMatchIds: List<String> get() = core.arrangedMatchIds
    var finishError: Exception?
        get() = core.finishError
        set(value) { core.finishError = value }
    var finishedWith: List<FinishTeamInput>?
        get() = core.finishedWith
        set(value) { core.finishedWith = value }
}

private class FakeCoreAPI : com.iturrizaga.fairplay.core.network.CoreAPI {
    override var token: String? = null
    override val unauthorizedEvents: Flow<Unit> = emptyFlow()

    var currentUserResult: Result<AuthUser> = Result.failure(IllegalStateException("not stubbed"))
    var getMatchResult: Result<Match> = Result.failure(IllegalStateException("not stubbed"))
    var logoutCalled = false
    var deleteAccountResult: Result<Unit> = Result.success(Unit)
    var updatePlayerResult: Result<Player> = Result.failure(IllegalStateException("not stubbed"))
    val playerUpdates = mutableListOf<Triple<PlayerPosition, PlayerPosition?, Long?>>()
    var deletedWithPassword: String? = null
    var unregisteredMatchId: String? = null
    var cancelledMatchId: String? = null
    var cancelMatchResult: Result<Match> = Result.failure(IllegalStateException("not stubbed"))
    var arrangeTeamsResult: Result<Match> = Result.failure(IllegalStateException("not stubbed"))
    val arrangedMatchIds = mutableListOf<String>()
    var finishedWith: List<FinishTeamInput>? = null

    override suspend fun fetchCurrentUser(): AuthUser = currentUserResult.getOrThrow()
    override suspend fun signup(email: String, password: String, name: String): Pair<AuthUser, String> = unexpected()
    override suspend fun login(email: String, password: String): Pair<AuthUser, String> = unexpected()
    override suspend fun logout() { logoutCalled = true }
    override suspend fun deleteAccount(password: String) {
        deletedWithPassword = password
        deleteAccountResult.getOrThrow()
    }
    override suspend fun createPlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long): String = unexpected()
    override suspend fun updatePlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long?): Player {
        playerUpdates.add(Triple(position, secondaryPosition, birthDate))
        return updatePlayerResult.getOrThrow()
    }
    override suspend fun fetchPlayers(): List<Player> = unexpected()
    override suspend fun getPlayer(playerId: String): Player = unexpected()
    override suspend fun fetchMatches(scope: String?): List<Match> = unexpected()
    override suspend fun getMatch(matchId: String): Match = getMatchResult.getOrThrow()
    override suspend fun createMatch(name: String, date: Long, location: String, matchType: MatchType, numTeams: Int): Match = unexpected()
    override suspend fun registerForMatch(matchId: String): Unit = unexpected()
    override suspend fun unregisterFromMatch(matchId: String) { unregisteredMatchId = matchId }
    override suspend fun arrangeTeams(matchId: String): Match {
        arrangedMatchIds.add(matchId)
        return arrangeTeamsResult.getOrThrow()
    }
    override suspend fun cancelMatch(matchId: String): Match {
        cancelledMatchId = matchId
        return cancelMatchResult.getOrThrow()
    }
    override suspend fun finishMatch(matchId: String, teams: List<FinishTeamInput>): Match {
        finishedWith = teams
        finishError?.let { throw it }
        return makeMatch(id = matchId, status = MatchStatus.FINISHED)
    }

    var finishError: Exception? = null

    private fun unexpected(): Nothing = throw IllegalStateException("unexpected call")
}

fun makeUser(id: String = "u1", isAdmin: Boolean = false, playerId: String? = "p1") =
    AuthUser(id = id, email = "$id@example.com", name = id, isAdmin = isAdmin, playerId = playerId)

fun makeMatch(
    id: String = "m1",
    status: MatchStatus = MatchStatus.CREATED,
    date: Long = 1_000L,
    finishedAt: Long? = null,
    registeredUserIds: List<String> = emptyList(),
    teams: List<Team> = emptyList()
) = Match(
    id = id,
    name = "Match $id",
    date = date,
    location = "Cancha",
    matchType = MatchType.FUTBOL_7,
    numTeams = 2,
    status = status,
    finishedAt = finishedAt,
    maxPlayers = 14,
    registeredCount = registeredUserIds.size,
    registeredPlayers = registeredUserIds.map {
        RegisteredPlayer(userId = it, playerId = "p-$it", name = it, position = PlayerPosition.MIDFIELDER, secondaryPosition = null, performance = 50.0)
    },
    teams = teams
)

fun makeTeam(id: String, memberIds: List<String>) = Team(
    id = id,
    name = "Team $id",
    score = null,
    result = null,
    members = memberIds.map { TeamMember(id = "m-$it", playerId = it, playerName = it, assignedPosition = PlayerPosition.MIDFIELDER, goalsScored = 0) }
)

fun makePlayer(id: String = "p1") = Player(
    id = id,
    userId = "u-$id",
    name = "Messi",
    position = PlayerPosition.FORWARD,
    secondaryPosition = null,
    wins = 0,
    losses = 0,
    totalGames = 0,
    goalsScored = 0,
    performance = 50.0,
    age = 30
)
