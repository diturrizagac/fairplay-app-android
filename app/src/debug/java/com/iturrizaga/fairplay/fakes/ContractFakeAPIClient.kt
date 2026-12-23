package com.iturrizaga.fairplay.fakes

import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.core.network.*
import com.iturrizaga.fairplay.features.auth.AuthUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class ContractFakeAPIClient(val backend: ContractFakeBackend = ContractFakeBackend()) :
    APIClient, com.iturrizaga.fairplay.core.network.passwordrecovery.PasswordRecoveryAPI by FakePasswordRecoveryAPI() {
    override var token: String? = null
    override val unauthorizedEvents: Flow<Unit> = emptyFlow()
    override suspend fun fetchConfig() = AppConfig(FeatureFlags(payments = true, passwordRecovery = true))
    override suspend fun fetchCurrentUser(): AuthUser = backend.user
    override suspend fun signup(email: String, password: String, name: String): Pair<AuthUser, String> {
        failFor(email)
        backend.user = AuthUser("new-user", email, name)
        return backend.user to "fake-token"
    }
    override suspend fun login(email: String, password: String): Pair<AuthUser, String> {
        failFor(email)
        return backend.user to "fake-token"
    }

    /** Emails that open the error states of 02 and 04 by hand. `profile...@` signs up and then fails to save the profile. */
    private fun failFor(email: String) = when (email.substringBefore('@')) {
        "offline" -> throw java.io.IOException("offline")
        "error" -> throw APIError.ServerError(500)
        "limit" -> throw APIError.Conflict("Too many attempts", "RATE_LIMITED")
        "wrong" -> throw APIError.Unauthorized()
        "taken" -> throw APIError.Conflict("Email already registered", "EMAIL_ALREADY_REGISTERED")
        else -> Unit
    }

    override suspend fun logout() { token = null }
    override suspend fun deleteAccount(password: String) { token = null }
    override suspend fun createPlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long): String {
        if (backend.user.email.startsWith("profile")) throw java.io.IOException("offline")
        backend.user = backend.user.copy(playerId = "player-new")
        backend.players.add(Player("player-new", backend.user.id, backend.user.name, position, secondaryPosition, 0, 0, 0, 0, 50.0, 25))
        return "player-new"
    }
    override suspend fun fetchPlayers(): List<Player> = backend.players.toList()
    override suspend fun fetchMatches(scope: String?): List<Match> = backend.matches.values.toList().let { matches ->
        when (scope) {
            "upcoming" -> matches.filter { it.isUpcoming }.sortedBy { it.date }
            "history" -> matches.filter { it.status == com.iturrizaga.fairplay.core.models.MatchStatus.FINISHED }.sortedByDescending { it.date }
            else -> matches.sortedBy { it.date }
        }
    }
    override suspend fun getMatch(matchId: String): Match = backend.matches[matchId] ?: throw APIError.NotFound()
    override suspend fun fetchMatchBySlug(slug: String): Match = backend.matches.values.firstOrNull { it.slug == slug } ?: throw APIError.NotFound()
    override suspend fun createMatch(name: String, date: Long, location: String, matchType: MatchType, numTeams: Int): Match {
        val id = "match-${java.util.UUID.randomUUID()}"
        val slug = java.util.UUID.randomUUID().toString().replace("-", "").take(12)
        return Match(id, name, date, location, matchType, numTeams, MatchStatus.CREATED, null,
            matchType.playersPerTeam * numTeams, 0, slug = slug, shareUrl = "https://convocados.pe/m/$slug").also { backend.matches[id] = it }
    }
    override suspend fun registerForMatch(matchId: String) {
        val match = getMatch(matchId)
        if (match.registeredPlayers.any { it.userId == backend.user.id }) return
        if (match.isFull) throw APIError.Conflict("Match is full")
        val player = backend.players.firstOrNull { it.id == backend.user.playerId } ?: throw APIError.NotFound()
        val roster = match.registeredPlayers + RegisteredPlayer(backend.user.id, player.id, player.name, player.position, player.secondaryPosition, player.performance)
        backend.matches[matchId] = match.copy(registeredPlayers = roster, registeredCount = roster.size, spotsLeft = match.maxPlayers - roster.size, viewer = match.viewer.copy(isRegistered = true))
    }
    override suspend fun unregisterFromMatch(matchId: String) {
        val match = getMatch(matchId)
        val roster = match.registeredPlayers.filterNot { it.userId == backend.user.id }
        backend.matches[matchId] = match.copy(registeredPlayers = roster, registeredCount = roster.size, spotsLeft = match.maxPlayers - roster.size, viewer = match.viewer.copy(isRegistered = false))
    }
    override suspend fun arrangeTeams(matchId: String): Match {
        val match = getMatch(matchId)
        val teams = (0 until match.numTeams).map { index ->
            Team("$matchId-team-$index", "Equipo ${index + 1}", null, null,
                match.registeredPlayers.filterIndexed { i, _ -> i % match.numTeams == index }.map { TeamMember("member-${it.playerId}", it.playerId, it.name, it.position, 0) }, 50.0)
        }
        return match.copy(status = MatchStatus.READY, teams = teams).also { backend.matches[matchId] = it }
    }
    override suspend fun finishMatch(matchId: String, teams: List<FinishTeamInput>): Match {
        val match = getMatch(matchId)
        val updated = match.teams.map { team ->
            val input = teams.firstOrNull { it.teamId == team.id }
            team.copy(score = input?.score, members = team.members.map { it.copy(goalsScored = input?.playerGoals?.get(it.playerId) ?: 0) })
        }
        return match.copy(status = MatchStatus.FINISHED, finishedAt = System.currentTimeMillis(), teams = updated).also { backend.matches[matchId] = it }
    }
    override suspend fun cancelMatch(matchId: String): Match = getMatch(matchId).copy(status = MatchStatus.CANCELLED).also { backend.matches[matchId] = it }
}
