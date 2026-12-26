package com.iturrizaga.fairplay.core.network.contract

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.MatchType
import com.iturrizaga.fairplay.core.models.PaymentStatus
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.models.TeamAssignment
import com.iturrizaga.fairplay.core.models.TeamResult
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.core.network.ApiDates
import com.iturrizaga.fairplay.core.network.AppEnvironment
import com.iturrizaga.fairplay.core.network.FinishTeamInput
import com.iturrizaga.fairplay.core.network.HttpAPIClient
import com.iturrizaga.fairplay.core.network.HttpTransport
import com.iturrizaga.fairplay.core.network.NetworkLogger
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private const val MATCH_ID = "match-1"
private const val PLAYER_ID = "player-1"
private const val SLUG = "k3V9xQ2mPa"
private const val KIND = "yape"

private data class Example(val file: String, val method: String, val path: String, val status: Int, val kind: String) {
    val endpoint = "$method ${path.removePrefix("/api/v1")}"
    val body: String get() = resource("examples/$file")
}

private fun resource(name: String): String =
    checkNotNull(Example::class.java.getResource("/contract/$name")) { "Missing contract/$name" }.readText()

private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

private fun JSONObject.assignments(): List<TeamAssignment> =
    getJSONArray("assignments").objects().map { TeamAssignment(it.getString("player_id"), it.getString("team_id")) }

private fun JSONObject.finishTeams(): List<FinishTeamInput> = getJSONArray("teams").objects().map { team ->
    val goals = team.getJSONObject("player_goals")
    FinishTeamInput(team.getString("team_id"), team.getInt("score"), goals.keys().asSequence().associateWith { goals.getInt(it) })
}

/** Answers with [status] and [response], and keeps what was sent. Unlike the desktop JVM's connection, it accepts PATCH. */
private class StubConnection(url: URL, private val status: Int, private val response: String) : HttpURLConnection(url) {
    private val sent = ByteArrayOutputStream()
    val sentBody: String get() = sent.toString("UTF-8")

    override fun setRequestMethod(value: String) {
        method = value
    }
    override fun getResponseCode() = status
    override fun getOutputStream() = sent
    override fun getInputStream() = response.byteInputStream()
    override fun getErrorStream() = response.byteInputStream()
    override fun connect() = Unit
    override fun disconnect() = Unit
    override fun usingProxy() = false
}

private typealias Call = suspend APIClient.(JSONObject) -> Any?

/** How the app calls each endpoint. The argument is the request example, or an empty object when there is none. */
private val calls: Map<String, Call> = mapOf(
    "POST /auth/signup" to { signup(it.optString("email"), it.optString("password"), it.optString("name")) },
    "POST /auth/login" to { login(it.optString("email"), it.optString("password")) },
    "GET /auth/me" to { fetchCurrentUser() },
    "DELETE /auth/me" to { deleteAccount(it.optString("password")) },
    "POST /auth/password/forgot" to { forgotPassword(it.optString("email")) },
    "POST /auth/password/reset" to {
        resetPassword(it.optString("email"), it.optString("code"), it.optString("password"))
    },
    "GET /players" to { fetchPlayers() },
    "POST /players/me" to {
        createPlayerProfile(it.position("position")!!, it.position("secondary_position"), it.birthDate()!!)
    },
    "PATCH /players/me" to {
        updatePlayerProfile(it.position("position")!!, it.position("secondary_position"), it.birthDate())
    },
    "GET /players/{player_id}" to { getPlayer(PLAYER_ID) },
    "GET /matches" to { fetchMatches() },
    "POST /matches" to {
        createMatch(
            it.getString("name"),
            ApiDates.parseDateTime(it.getString("date"))!!,
            it.getString("location"),
            MatchType.fromApi(it.getString("match_type")),
            it.getInt("num_teams")
        )
    },
    "GET /matches/by-slug/{slug}" to { fetchMatchBySlug(SLUG) },
    "GET /matches/{match_id}" to { getMatch(MATCH_ID) },
    "POST /matches/{match_id}/register" to { registerForMatch(MATCH_ID) },
    "POST /matches/{match_id}/teams" to { arrangeTeams(MATCH_ID) },
    "POST /matches/{match_id}/teams/preview" to { previewTeams(MATCH_ID, it.assignments()) },
    "PATCH /matches/{match_id}/teams" to { updateTeams(MATCH_ID, it.assignments()) },
    "DELETE /matches/{match_id}/players/{player_id}" to { removePlayer(MATCH_ID, PLAYER_ID) },
    "POST /matches/{match_id}/finish" to { finishMatch(MATCH_ID, it.finishTeams()) },
    "POST /matches/{match_id}/cancel" to { cancelMatch(MATCH_ID) },
    "GET /config" to { fetchConfig() },
    "GET /payment-methods/me" to { getPaymentMethods() },
    "PUT /payment-methods/me/{kind}" to {
        putPaymentMethod(KIND, it.getString("phone"), it.getString("display_name"), it.getBoolean("enabled"))
    },
    "PUT /matches/{match_id}/payment-setup" to {
        val methods = it.getJSONArray("methods")
        putPaymentSetup(MATCH_ID, it.getInt("court_total_cents"), (0 until methods.length()).map(methods::getString))
    },
    "POST /matches/{match_id}/payments/me/report" to { reportPayment(MATCH_ID) },
    "GET /matches/{match_id}/payments" to { getPaymentStatus(MATCH_ID) },
    "PUT /matches/{match_id}/payments/{player_id}" to { setPaymentStatus(MATCH_ID, PLAYER_ID, it.getString("status")) },
    "POST /matches/{match_id}/waitlist" to { joinWaitlist(MATCH_ID) }
)

/** The app needs only the success of these, and returns nothing. */
private val ignoredBodies = setOf("POST /auth/password/forgot", "POST /matches/{match_id}/register")

private fun JSONObject.position(key: String) = PlayerPosition.fromApi(optString(key))
private fun JSONObject.birthDate(): Long? = ApiDates.parseDate(optString("birth_date"))

/** The API's contract examples, copied by scripts/sync-contract.sh, through the app's real client. */
class ContractExamplesTest {
    private val examples = JSONArray(resource("index.json")).objects().map {
        Example(it.getString("file"), it.getString("method"), it.getString("path"), it.getInt("status"), it.getString("kind"))
    }
    private val requests = examples.filter { it.kind == "request" }
    private val responses = examples.filter { it.kind == "response" }

    @Before
    fun silenceLogger() {
        NetworkLogger.write = {}
    }

    private fun run(request: Example?, response: Example?, endpoint: Example): Pair<StubConnection, Any?> {
        val call = checkNotNull(calls[endpoint.endpoint]) { "Unmapped: ${endpoint.endpoint} (${endpoint.file})" }
        lateinit var connection: StubConnection
        val transport = HttpTransport(AppEnvironment.LOCAL, open = { url ->
            StubConnection(url, response?.status ?: endpoint.status, response?.body.orEmpty()).also { connection = it }
        })
        val result = runBlocking { HttpAPIClient(transport).call(JSONObject(request?.body ?: "{}")) }
        return connection to result
    }

    private fun decode(file: String): Any? {
        val response = responses.single { it.file == file }
        return run(requests.firstOrNull { it.endpoint == response.endpoint }, response, response).second
    }

    @Test
    fun `index and example files match`() {
        assertTrue(requests.isNotEmpty())
        assertTrue(responses.isNotEmpty())
        examples.forEach { assertTrue(it.file, it.body.isNotBlank()) }
    }

    @Test
    fun `every response decodes`() {
        responses.filter { it.status < 400 }.forEach { response ->
            val result = try {
                decode(response.file)
            } catch (e: Exception) {
                throw AssertionError("${response.file} does not decode", e)
            }
            assertNotNull(response.file, result)
            if (response.endpoint !in ignoredBodies) assertTrue("${response.file} is ignored", result != Unit)
            // Rows with an unknown position are dropped, so an empty list here means a contract difference.
            if (result is List<*>) assertTrue(response.file, result.isNotEmpty())
            if (result is Match) {
                val json = JSONObject(response.body)
                assertEquals(response.file, json.getJSONArray("registered_players").length(), result.registeredPlayers.size)
                assertEquals(response.file, json.getJSONArray("teams").length(), result.teams.size)
                assertTrue(response.file, result.status != MatchStatus.UNKNOWN && result.date != 0L)
            }
        }
    }

    @Test
    fun `every request matches what the app sends`() {
        requests.forEach { request ->
            val response = responses.firstOrNull { it.endpoint == request.endpoint && it.status == request.status }
            val (connection, _) = run(request, response, request)
            val path = request.path.replace("{match_id}", MATCH_ID).replace("{player_id}", PLAYER_ID)
                .replace("{kind}", KIND).replace("{slug}", SLUG)
            assertEquals(request.file, "${request.method} $path", "${connection.requestMethod} ${connection.url.path}")
            val expected = JSONObject(request.body)
            // PATCH keeps what is missing, so the app sends null to remove the second position.
            if (request.file == "patch_players_me_request.json") expected.put("secondary_position", JSONObject.NULL)
            val sent = JSONObject(connection.sentBody)
            assertTrue("${request.file}: expected $expected, sent $sent", expected.similar(sent))
        }
    }

    @Test
    fun `an unchanged birth date is not sent`() {
        lateinit var connection: StubConnection
        val player = responses.single { it.file == "patch_players_me_response.json" }
        val transport = HttpTransport(AppEnvironment.LOCAL, open = { url ->
            StubConnection(url, player.status, player.body).also { connection = it }
        })
        runBlocking { HttpAPIClient(transport).updatePlayerProfile(PlayerPosition.FORWARD, null, null) }
        assertEquals(setOf("position", "secondary_position"), JSONObject(connection.sentBody).keySet())
    }

    @Test
    fun `error example keeps its code and status`() {
        val error = assertThrows(APIError.Conflict::class.java) { decode("error.json") }
        assertEquals("MATCH_FULL", error.code)
        assertEquals(409, error.status)
        assertEquals("El partido está lleno", error.message)
    }

    @Test
    fun `finished match keeps its result and the fraction of a second`() {
        val match = decode("post_matches_match_id_finish_response.json") as Match
        assertEquals(MatchStatus.FINISHED, match.status)
        assertEquals(ApiDates.parseDateTime("2026-12-08T18:00:00Z")!! + 123, match.finishedAt)
        assertEquals(listOf(2, 1), match.teams.map { it.score })
        assertEquals(listOf(TeamResult.WIN, TeamResult.LOSS), match.teams.map { it.result })
        assertEquals(TeamResult.WIN, match.viewer.result)
    }

    @Test
    fun `payments waitlist and birth date keep their values`() {
        val payments = decode("get_matches_match_id_payments_response.json") as PaymentStatus
        assertEquals(listOf("pending", "reported", "confirmed", "confirmed"), payments.items.map { it.status })
        assertEquals(listOf(false, false, false, true), payments.items.map { it.refundPending })
        val listed = (decode("matches_with_payment.json") as List<*>).first() as Match
        assertNotNull(listed.payment)
        assertNull(listed.payment?.methods)
        assertEquals(2, (decode("match_with_waitlist_teams_payment.json") as Match).viewer.waitlistPosition)
        val player = decode("get_players_player_id_response.json") as Player
        assertEquals(ApiDates.parseDate("1990-01-01"), player.birthDate)
        assertEquals(PlayerPosition.MIDFIELDER, player.secondaryPosition)
    }
}
