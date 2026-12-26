package com.iturrizaga.fairplay.core.network

import com.iturrizaga.fairplay.core.network.passwordrecovery.PasswordRecoveryAPI
import com.iturrizaga.fairplay.core.network.passwordrecovery.HttpPasswordRecoveryAPI
import com.iturrizaga.fairplay.core.network.matchlink.MatchLinkAPI
import com.iturrizaga.fairplay.core.network.matchlink.HttpMatchLinkAPI
import com.iturrizaga.fairplay.core.network.teams.TeamsAPI
import com.iturrizaga.fairplay.core.network.teams.HttpTeamsAPI
import com.iturrizaga.fairplay.core.network.payments.PaymentsAPI
import com.iturrizaga.fairplay.core.network.payments.HttpPaymentsAPI
import com.iturrizaga.fairplay.core.network.waitlist.WaitlistAPI
import com.iturrizaga.fairplay.core.network.waitlist.HttpWaitlistAPI
import com.iturrizaga.fairplay.core.network.config.ConfigAPI
import com.iturrizaga.fairplay.core.network.config.HttpConfigAPI
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchViewer
import com.iturrizaga.fairplay.core.models.Balance
import com.iturrizaga.fairplay.core.models.MatchPayment
import com.iturrizaga.fairplay.core.models.PaymentMethodPublic
import com.iturrizaga.fairplay.core.models.PaymentSummary
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.MatchType
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.models.RegisteredPlayer
import com.iturrizaga.fairplay.core.models.Team
import com.iturrizaga.fairplay.core.models.TeamMember
import com.iturrizaga.fairplay.core.models.TeamResult
import com.iturrizaga.fairplay.features.auth.AuthUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

interface APIClient : CoreAPI, PasswordRecoveryAPI, MatchLinkAPI, TeamsAPI, PaymentsAPI, WaitlistAPI, ConfigAPI

class HttpAPIClient internal constructor(transport: HttpTransport) : APIClient,
    CoreAPI by HttpCoreAPI(transport),
    PasswordRecoveryAPI by HttpPasswordRecoveryAPI(transport),
    MatchLinkAPI by HttpMatchLinkAPI(transport),
    TeamsAPI by HttpTeamsAPI(transport),
    PaymentsAPI by HttpPaymentsAPI(transport),
    WaitlistAPI by HttpWaitlistAPI(transport),
    ConfigAPI by HttpConfigAPI(transport) {
    constructor(environment: AppEnvironment, languageProvider: () -> Language = { Language.ENGLISH }) :
        this(HttpTransport(environment, languageProvider))
}

internal class HttpCoreAPI(private val transport: HttpTransport) : CoreAPI {
    override var token: String?
        get() = transport.token
        set(value) { transport.token = value }
    override val unauthorizedEvents: Flow<Unit> get() = transport.unauthorizedEvents

    private fun getObject(path: String) = transport.getObject(path)
    private fun getArray(path: String) = transport.getArray(path)
    private fun postObject(path: String, body: JSONObject?, authorized: Boolean = true) = transport.postObject(path, body, authorized)
    private fun postVoid(path: String) = transport.postVoid(path)
    private fun deleteRequest(path: String) = transport.deleteRequest(path)
    private fun send(method: String, path: String, body: JSONObject? = null, authorized: Boolean = true, reportUnauthorized: Boolean = true) =
        transport.send(method, path, body, authorized, reportUnauthorized)

    // MARK: - Auth

    // The blocking call can't be interrupted. It runs outside the caller, so a caller's timeout does not wait for the socket.
    // The session check handles its own 401; a late one must not clear the token behind a retry.
    override suspend fun fetchCurrentUser(): AuthUser =
        CoroutineScope(Dispatchers.IO).async { JSONObject(send("GET", "/auth/me", reportUnauthorized = false)).toAuthUser() }.await()

    override suspend fun signup(email: String, password: String, name: String): Pair<AuthUser, String> = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
            put("name", name)
        }
        val json = postObject("/auth/signup", body, authorized = false)
        Pair(json.getJSONObject("user").toAuthUser(), json.getString("access_token"))
    }

    override suspend fun login(email: String, password: String): Pair<AuthUser, String> = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
        }
        val json = postObject("/auth/login", body, authorized = false)
        Pair(json.getJSONObject("user").toAuthUser(), json.getString("access_token"))
    }

    override suspend fun logout(): Unit = withContext(Dispatchers.IO) {
        postVoid("/auth/logout")
    }

    override suspend fun deleteAccount(password: String): Unit = withContext(Dispatchers.IO) {
        val body = JSONObject().put("password", password)
        try {
            // A 401 here means the password was wrong, not that the session expired: don't log the user out.
            send("DELETE", "/auth/me", body, reportUnauthorized = false)
        } catch (_: APIError.Unauthorized) {
            throw APIError.InvalidPassword()
        }
    }

    // MARK: - Players

    override suspend fun createPlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long): String = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("position", position.apiValue)
            put("secondary_position", secondaryPosition?.apiValue ?: JSONObject.NULL)
            put("birth_date", ApiDates.formatDate(birthDate))
        }
        postObject("/players/me", body).getString("id")
    }

    override suspend fun updatePlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long?): Player = withContext(Dispatchers.IO) {
        val body = JSONObject().put("position", position.apiValue)
            .put("secondary_position", secondaryPosition?.apiValue ?: JSONObject.NULL)
        if (birthDate != null) body.put("birth_date", ApiDates.formatDate(birthDate))
        transport.patchObject("/players/me", body).toPlayer() ?: throw IllegalArgumentException("Invalid player position")
    }

    override suspend fun fetchPlayers(): List<Player> = withContext(Dispatchers.IO) {
        getArray("/players").objects().mapNotNull { it.toPlayer() }
    }

    override suspend fun getPlayer(playerId: String): Player = withContext(Dispatchers.IO) {
        getObject("/players/$playerId").toPlayer() ?: throw IllegalArgumentException("Invalid player position")
    }

    // MARK: - Matches

    override suspend fun fetchMatches(scope: String?): List<Match> = withContext(Dispatchers.IO) {
        getArray(if (scope == null) "/matches" else "/matches?scope=$scope").objects().map { it.toMatch() }
    }

    override suspend fun getMatch(matchId: String): Match = withContext(Dispatchers.IO) {
        getObject("/matches/$matchId").toMatch()
    }

    override suspend fun createMatch(name: String, date: Long, location: String, matchType: MatchType, numTeams: Int): Match = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("name", name)
            put("date", ApiDates.formatDateTime(date))
            put("location", location)
            put("match_type", matchType.apiValue)
            put("num_teams", numTeams)
        }
        postObject("/matches", body).toMatch()
    }

    override suspend fun registerForMatch(matchId: String): Unit = withContext(Dispatchers.IO) {
        postVoid("/matches/$matchId/register")
    }

    override suspend fun unregisterFromMatch(matchId: String): Unit = withContext(Dispatchers.IO) {
        deleteRequest("/matches/$matchId/register")
    }

    // MARK: - Admin: match lifecycle

    override suspend fun arrangeTeams(matchId: String): Match = withContext(Dispatchers.IO) {
        postObject("/matches/$matchId/teams", null).toMatch()
    }

    override suspend fun finishMatch(matchId: String, teams: List<FinishTeamInput>): Match = withContext(Dispatchers.IO) {
        val teamsJson = JSONArray()
        teams.forEach { team ->
            teamsJson.put(JSONObject().apply {
                put("team_id", team.teamId)
                put("score", team.score)
                put("player_goals", JSONObject(team.playerGoals.filterValues { it > 0 }))
            })
        }
        postObject("/matches/$matchId/finish", JSONObject().put("teams", teamsJson)).toMatch()
    }

    override suspend fun cancelMatch(matchId: String): Match = withContext(Dispatchers.IO) {
        postObject("/matches/$matchId/cancel", null).toMatch()
    }

    // MARK: - Parsing

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

    private fun JSONObject.optStringOrNull(key: String): String? = if (isNull(key)) null else getString(key)

    private fun JSONObject.toAuthUser() = AuthUser(
        id       = getString("id"),
        email    = getString("email"),
        name     = optString("name", ""),
        isAdmin  = optBoolean("is_admin", false),
        playerId = optStringOrNull("player_id")
    )

    internal fun JSONObject.toPlayer(): Player? {
        val position = PlayerPosition.fromApi(getString("position")) ?: return null
        return Player(
            id                = getString("id"),
            userId            = optStringOrNull("user_id"),
            name              = getString("name"),
            position          = position,
            secondaryPosition = PlayerPosition.fromApi(optStringOrNull("secondary_position")),
            wins              = getInt("wins"),
            losses            = getInt("losses"),
            totalGames        = getInt("total_games"),
            goalsScored       = getInt("goals_scored"),
            performance       = getDouble("performance"),
            age               = getInt("age"),
            photoUrl          = optStringOrNull("photo_url"),
            winRatePercent    = optInt("win_rate_percent", 0),
            birthDate         = optStringOrNull("birth_date")?.let(ApiDates::parseDate)
        )
    }

    internal fun JSONObject.toMatch() = Match(
        id                = getString("id"),
        name              = getString("name"),
        date              = ApiDates.parseDateTime(getString("date")) ?: 0L,
        location          = getString("location"),
        matchType         = MatchType.fromApi(getString("match_type")),
        numTeams          = getInt("num_teams"),
        status            = MatchStatus.fromApi(getString("status")),
        finishedAt        = optStringOrNull("finished_at")?.let { ApiDates.parseDateTime(it) },
        maxPlayers        = getInt("max_players"),
        registeredCount   = getInt("registered_count"),
        registeredPlayers = optJSONArray("registered_players")?.objects()?.mapNotNull { it.toRegisteredPlayer() }.orEmpty(),
        teams             = optJSONArray("teams")?.objects()?.map { it.toTeam() }.orEmpty(),
        slug              = optString("slug", ""),
        shareUrl          = optString("share_url", ""),
        spotsLeft         = optInt("spots_left", (getInt("max_players") - getInt("registered_count")).coerceAtLeast(0)),
        minPlayersToArrange = optInt("min_players_to_arrange", getInt("max_players")),
        waitlistCount     = optInt("waitlist_count", 0),
        viewer            = optJSONObject("viewer")?.let { MatchViewer(it.optBoolean("is_registered", false), if (it.isNull("waitlist_position")) null else it.getInt("waitlist_position"), TeamResult.fromApi(it.optStringOrNull("result"))) } ?: MatchViewer(),
        balance           = optJSONObject("balance")?.let { Balance(it.getInt("percent"), it.getString("label")) },
        payment           = optJSONObject("payment")?.let { payment -> MatchPayment(
            payment.getString("currency"), payment.getInt("fee_per_player_cents"),
            payment.optJSONArray("methods")?.objects()?.map { PaymentMethodPublic(it.getString("kind"), it.getString("phone"), it.getString("display_name")) },
            payment.optStringOrNull("my_status"), payment.optJSONObject("summary")?.let { PaymentSummary(it.getInt("court_total_cents"), it.getInt("collected_cents"), it.getInt("confirmed_count"), it.getInt("reported_count"), it.getInt("registered_count")) }
        ) }
    )

    private fun JSONObject.toRegisteredPlayer(): RegisteredPlayer? {
        val position = PlayerPosition.fromApi(getString("position")) ?: return null
        return RegisteredPlayer(
            userId            = getString("user_id"),
            playerId          = getString("player_id"),
            name              = getString("name"),
            position          = position,
            secondaryPosition = PlayerPosition.fromApi(optStringOrNull("secondary_position")),
            performance       = getDouble("performance")
        )
    }

    private fun JSONObject.toTeam() = Team(
        id      = getString("id"),
        name    = getString("name"),
        score   = if (isNull("score")) null else getInt("score"),
        result  = TeamResult.fromApi(optStringOrNull("result")),
        averageLevel = if (isNull("average_level")) null else getDouble("average_level"),
        members = getJSONArray("members").objects().map { member ->
            TeamMember(
                id               = member.getString("id"),
                playerId         = member.getString("player_id"),
                playerName       = member.getString("player_name"),
                assignedPosition = PlayerPosition.fromApi(member.getString("assigned_position")) ?: PlayerPosition.MIDFIELDER,
                goalsScored      = member.getInt("goals_scored"),
                position         = PlayerPosition.fromApi(member.optStringOrNull("position")),
                performance      = if (member.isNull("performance")) null else member.getDouble("performance")
            )
        }
    )

}
