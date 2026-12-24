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
    private var restoreFailureShown = false
    override suspend fun fetchCurrentUser(): AuthUser {
        if (!restoreFailureShown) {
            when (token) {
                "fake-restore-offline" -> { restoreFailureShown = true; throw java.io.IOException("offline") }
                "fake-restore-error" -> { restoreFailureShown = true; throw APIError.ServerError(500) }
                "fake-restore-timeout" -> { restoreFailureShown = true; kotlinx.coroutines.delay(11_000) }
            }
        }
        return backend.user
    }
    override suspend fun signup(email: String, password: String, name: String): Pair<AuthUser, String> {
        failFor(email)
        backend.accountDeleted = false
        backend.user = AuthUser("new-user", email, name)
        return backend.user to "fake-token"
    }
    override suspend fun login(email: String, password: String): Pair<AuthUser, String> {
        failFor(email)
        if (backend.accountDeleted) throw APIError.Unauthorized()
        backend.user = backend.user.copy(isAdmin = email.substringBefore('@') != "player-only")
        val restoreScenario = email.substringBefore('@')
        val token = if (restoreScenario in setOf("restore-offline", "restore-error", "restore-timeout")) "fake-$restoreScenario" else "fake-token"
        return backend.user to token
    }

    /** Emails that open the error states of 02 and 04 by hand. `profile...@` signs up and then fails to save the profile. `restore-offline@`, `restore-error@`, and `restore-timeout@` fail the first session restore after relaunch. */
    private fun failFor(email: String) = when (email.substringBefore('@')) {
        "offline" -> throw java.io.IOException("offline")
        "error" -> throw APIError.ServerError(500)
        "limit" -> throw APIError.Conflict("Too many attempts", "RATE_LIMITED")
        "wrong" -> throw APIError.Unauthorized()
        "taken" -> throw APIError.Conflict("Email already registered", "EMAIL_ALREADY_REGISTERED")
        else -> Unit
    }

    override suspend fun logout() { token = null }
    override suspend fun deleteAccount(password: String) {
        if (password == "wrong") throw APIError.InvalidPassword()
        if (password == "offline") throw java.io.IOException("offline")
        backend.players.removeAll { it.userId == backend.user.id }
        backend.accountDeleted = true
        token = null
    }
    override suspend fun createPlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long): String {
        if (backend.user.email.startsWith("profile")) throw java.io.IOException("offline")
        backend.user = backend.user.copy(playerId = "player-new")
        backend.players.add(Player("player-new", backend.user.id, backend.user.name, position, secondaryPosition, 0, 0, 0, 0, 50.0, 25, birthDate = birthDate))
        return "player-new"
    }
    override suspend fun updatePlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long): Player {
        val index = backend.players.indexOfFirst { it.id == backend.user.playerId }
        if (index < 0) throw APIError.NotFound()
        return backend.players[index].copy(position = position, secondaryPosition = secondaryPosition, birthDate = birthDate).also { backend.players[index] = it }
    }
    override suspend fun fetchPlayers(): List<Player> = backend.players.toList()
    override suspend fun getPlayer(playerId: String): Player = backend.players.firstOrNull { it.id == playerId } ?: throw APIError.NotFound()
    override suspend fun fetchMatches(scope: String?): List<Match> = backend.matches.values.toList().let { matches ->
        when (scope) {
            "upcoming" -> matches.filter { it.isUpcoming }.sortedBy { it.date }
            "history" -> matches.filter { it.status == com.iturrizaga.fairplay.core.models.MatchStatus.FINISHED }.sortedByDescending { it.date }
            else -> matches.sortedBy { it.date }
        }
    }
    override suspend fun getMatch(matchId: String): Match {
        val match = backend.matches[matchId] ?: throw APIError.NotFound()
        val queue = backend.waitlists[matchId].orEmpty()
        return match.copy(waitlistCount = queue.size, viewer = match.viewer.copy(
            isRegistered = match.registeredPlayers.any { it.userId == backend.user.id },
            waitlistPosition = queue.indexOf(backend.user.id).let { if (it < 0) null else it + 1 }
        ))
    }
    override suspend fun joinWaitlist(matchId: String): WaitlistEntry {
        val match = getMatch(matchId)
        val queue = backend.waitlists.getOrPut(matchId) { mutableListOf() }
        val existing = queue.indexOf(backend.user.id)
        if (existing >= 0) return WaitlistEntry(matchId, existing + 1, queue.size)
        if (match.status != MatchStatus.CREATED) throw APIError.Conflict("Closed", "INVALID_MATCH_STATE")
        if (match.date <= System.currentTimeMillis()) throw APIError.Conflict("Past", "MATCH_DATE_IN_PAST")
        if (match.viewer.isRegistered) throw APIError.Conflict("Registered", "ALREADY_REGISTERED")
        if (backend.user.playerId == null) throw APIError.Conflict("Profile required", "PLAYER_PROFILE_REQUIRED")
        if (!match.isFull) throw APIError.Conflict("Not full", "MATCH_NOT_FULL")
        queue.add(backend.user.id)
        return WaitlistEntry(matchId, queue.size, queue.size)
    }
    override suspend fun leaveWaitlist(matchId: String) {
        getMatch(matchId)
        backend.waitlists[matchId]?.remove(backend.user.id)
    }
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
        backend.waitlists[matchId]?.remove(backend.user.id)
        val roster = match.registeredPlayers + RegisteredPlayer(backend.user.id, player.id, player.name, player.position, player.secondaryPosition, player.performance)
        backend.matches[matchId] = match.copy(registeredPlayers = roster, registeredCount = roster.size, spotsLeft = match.maxPlayers - roster.size, viewer = match.viewer.copy(isRegistered = true))
    }
    override suspend fun unregisterFromMatch(matchId: String) {
        val match = getMatch(matchId)
        val roster = match.registeredPlayers.filterNot { it.userId == backend.user.id }.toMutableList()
        val queue = backend.waitlists[matchId]
        if (match.status == MatchStatus.CREATED && roster.size < match.registeredPlayers.size && !queue.isNullOrEmpty()) {
            val promoted = queue.removeAt(0)
            backend.players.firstOrNull { it.userId == promoted }?.let { player ->
                roster.add(RegisteredPlayer(promoted, player.id, player.name, player.position, player.secondaryPosition, player.performance))
            }
        }
        backend.matches[matchId] = match.copy(registeredPlayers = roster, registeredCount = roster.size, spotsLeft = match.maxPlayers - roster.size, viewer = match.viewer.copy(isRegistered = false))
    }
    override suspend fun arrangeTeams(matchId: String): Match {
        val match = getMatch(matchId)
        if (matchId == "match-teams-retry" && backend.failNextTeamsBuild) {
            backend.failNextTeamsBuild = false
            throw IllegalStateException("simulated offline")
        }
        val firstPlayer = match.registeredPlayers.firstOrNull()?.playerId
        val offset = if (match.teams.firstOrNull()?.members?.firstOrNull()?.playerId == firstPlayer) 1 else 0
        val teams = (0 until match.numTeams).map { index ->
            Team("$matchId-team-$index", "Equipo ${index + 1}", null, null,
                match.registeredPlayers.filterIndexed { i, _ -> (i + offset) % match.numTeams == index }.map { TeamMember("member-${it.playerId}", it.playerId, it.name, it.position, 0, it.position, it.performance) }, 50.0)
        }
        return match.copy(status = MatchStatus.READY, teams = teams, balance = com.iturrizaga.fairplay.core.models.Balance(100, "even")).also { backend.matches[matchId] = it }
    }
    override suspend fun previewTeams(matchId: String, assignments: List<TeamAssignment>): TeamsPreview {
        val updated = assignedMatch(getMatch(matchId), assignments)
        return TeamsPreview(updated.teams.map { TeamPreview(it.id, it.averageLevel) }, updated.balance ?: Balance(100, "even"))
    }

    override suspend fun updateTeams(matchId: String, assignments: List<TeamAssignment>): Match =
        assignedMatch(getMatch(matchId), assignments).also { backend.matches[matchId] = it }

    private fun assignedMatch(match: Match, assignments: List<TeamAssignment>): Match {
        if (match.status != MatchStatus.READY) throw com.iturrizaga.fairplay.core.network.APIError.Conflict("Changed", "INVALID_MATCH_STATE")
        val all = match.teams.flatMap { it.members }
        if (assignments.isEmpty() || assignments.size > 4 || assignments.map { it.playerId }.distinct().size != assignments.size || assignments.any { a -> all.none { it.playerId == a.playerId } || match.teams.none { it.id == a.teamId } }) throw com.iturrizaga.fairplay.core.network.APIError.Conflict("Invalid", "INVALID_TEAM_ASSIGNMENT")
        val teams = match.teams.map { team ->
            val members = team.members.filter { member -> assignments.none { it.playerId == member.playerId && it.teamId != team.id } } + assignments.filter { it.teamId == team.id && team.members.none { member -> member.playerId == it.playerId } }.map { a -> all.first { it.playerId == a.playerId } }
            team.copy(members = members, averageLevel = members.mapNotNull { it.performance }.average().takeUnless { it.isNaN() })
        }
        if (teams.any { it.members.isEmpty() }) throw com.iturrizaga.fairplay.core.network.APIError.Conflict("Empty", "TEAM_WOULD_BE_EMPTY")
        return match.copy(teams = teams, balance = fakeBalance(teams))
    }

    private fun fakeBalance(teams: List<Team>): Balance {
        val averages = teams.mapNotNull { it.averageLevel }
        val percent = if (averages.isEmpty()) 100 else java.math.BigDecimal.valueOf(100 - (averages.maxOrNull()!! - averages.minOrNull()!!)).setScale(0, java.math.RoundingMode.HALF_UP).toInt().coerceIn(0, 100)
        return Balance(percent, if (percent >= 90) "even" else if (percent >= 75) "fair" else "uneven")
    }

    override suspend fun removePlayer(matchId: String, playerId: String): Match {
        val match = getMatch(matchId)
        if (match.status != MatchStatus.READY && match.status != MatchStatus.CREATED) throw com.iturrizaga.fairplay.core.network.APIError.Conflict("Changed", "INVALID_MATCH_STATE")
        if (match.registeredPlayers.none { it.playerId == playerId }) return match
        if (match.status == MatchStatus.READY && match.teams.any { team -> team.members.size == 1 && team.members.any { it.playerId == playerId } }) throw com.iturrizaga.fairplay.core.network.APIError.Conflict("Empty", "TEAM_WOULD_BE_EMPTY")
        val roster = match.registeredPlayers.filterNot { it.playerId == playerId }
        val teams = match.teams.map { team ->
            val members = team.members.filterNot { it.playerId == playerId }
            team.copy(members = members, averageLevel = members.mapNotNull { it.performance }.average().takeUnless { it.isNaN() })
        }
        return match.copy(registeredPlayers = roster, registeredCount = roster.size, spotsLeft = (match.maxPlayers - roster.size).coerceAtLeast(0), teams = teams, balance = if (teams.isEmpty()) null else fakeBalance(teams), viewer = if (playerId == backend.user.playerId) match.viewer.copy(isRegistered = false) else match.viewer).also { backend.matches[matchId] = it }
    }

    override suspend fun finishMatch(matchId: String, teams: List<FinishTeamInput>): Match {
        val match = getMatch(matchId)
        if (match.status != MatchStatus.READY) throw APIError.Conflict("Invalid match state", "INVALID_MATCH_STATE")
        if (matchId == "match-teams-retry" && backend.failNextFinish) {
            backend.failNextFinish = false
            throw java.io.IOException("offline")
        }
        if (teams.size != match.teams.size || teams.map { it.teamId }.toSet() != match.teams.map { it.id }.toSet() || teams.any { input ->
            val team = match.teams.first { it.id == input.teamId }
            input.score < 0 || input.playerGoals.values.any { it < 0 } || input.playerGoals.values.sum() > input.score || input.playerGoals.keys.any { id -> team.members.none { it.playerId == id } }
        }) throw APIError.Conflict("Invalid finish payload", "INVALID_FINISH_PAYLOAD")
        val maxScore = teams.maxOf { it.score }
        val winners = teams.count { it.score == maxScore }
        val updated = match.teams.map { team ->
            val input = teams.first { it.teamId == team.id }
            val result = if (input.score < maxScore) TeamResult.LOSS else if (winners > 1) TeamResult.DRAW else TeamResult.WIN
            team.copy(score = input.score, result = result, members = team.members.map { it.copy(goalsScored = input.playerGoals[it.playerId] ?: 0) })
        }
        updated.forEach { team -> team.members.forEach { member ->
            val playerIndex = backend.players.indexOfFirst { it.id == member.playerId }
            if (playerIndex >= 0) {
                val player = backend.players[playerIndex]
                val games = player.totalGames + 1
                val wins = player.wins + if (team.result == TeamResult.WIN) 1 else 0
                backend.players[playerIndex] = player.copy(wins = wins, losses = player.losses + if (team.result == TeamResult.LOSS) 1 else 0, totalGames = games, goalsScored = player.goalsScored + member.goalsScored, winRatePercent = 100 * wins / games)
            }
        } }
        val viewerResult = updated.firstOrNull { team -> team.members.any { it.playerId == backend.user.playerId } }?.result
        return match.copy(status = MatchStatus.FINISHED, finishedAt = System.currentTimeMillis(), teams = updated, viewer = match.viewer.copy(result = viewerResult)).also { backend.matches[matchId] = it }
    }
    override suspend fun cancelMatch(matchId: String): Match = getMatch(matchId).copy(status = MatchStatus.CANCELLED).also { backend.matches[matchId] = it }
}
