package com.iturrizaga.fairplay.core.network

import com.iturrizaga.fairplay.core.models.MatchStatus
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class ContractDecodingTest {
    private val client = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL))

    // 33-1: PlayerRead shape used by PATCH /players/me. The RC1 delta contains no JSON example.
    @Test fun `33-1 player patch response decodes birth date and positions`() {
        val json = JSONObject("""{"id":"p1","user_id":"u1","name":"Alex","position":"forward","secondary_position":"midfielder","wins":3,"losses":2,"total_games":5,"goals_scored":4,"performance":50.0,"birth_date":"2000-01-01","age":26,"photo_url":null,"win_rate_percent":60}""")
        val player = client.run { json.toPlayer() }!!
        assertEquals(946684800000L, player.birthDate)
        assertEquals("forward", player.position.apiValue)
        assertEquals("midfielder", player.secondaryPosition?.apiValue)
    }

    @Test fun `24-2 finish endpoint decodes MatchRead contract example and older response`() {
        val json = JSONObject("""{
          "id":"6b0c...", "name":"Jueves de pichanga", "date":"2026-12-11T01:30:00Z",
          "location":"Cancha Los Pinos, Surco", "match_type":"futbol_7", "num_teams":2,
          "status":"created", "finished_at":null, "max_players":14, "registered_count":12,
          "registered_players":[{"user_id":"a1..","player_id":"p1..","name":"Diego Iturrizaga","position":"forward","secondary_position":"midfielder","performance":82.0}],
          "teams":[], "slug":"k3V9xQ2mPa", "share_url":"https://convocados.pe/m/k3V9xQ2mPa",
          "spots_left":2, "min_players_to_arrange":14, "waitlist_count":0,
          "viewer":{"is_registered":true,"waitlist_position":null,"result":null}, "balance":null,
          "payment":{"currency":"PEN","fee_per_player_cents":1000,"methods":[{"kind":"yape","phone":"987654321","display_name":"Diego I."}],"my_status":"pending","summary":null}
        }""")
        val match = client.run { json.toMatch() }
        assertEquals("k3V9xQ2mPa", match.slug)
        assertEquals(2, match.spotsLeft)
        assertTrue(match.viewer.isRegistered)
        assertEquals("Diego I.", match.payment?.methods?.single()?.displayName)
        assertEquals(82.0, match.registeredPlayers.single().performance, 0.0)
        listOf("slug", "share_url", "spots_left", "min_players_to_arrange", "waitlist_count", "viewer", "balance", "payment").forEach { json.remove(it) }
        val old = client.run { json.toMatch() }
        assertEquals(2, old.spotsLeft)
        assertEquals(14, old.minPlayersToArrange)
        assertNull(old.payment)
    }

    @Test fun errorBodyKeepsItsCode() {
        val body = """{ "http_status": 409, "error_code": "MATCH_FULL", "error_description": "El partido está lleno" }"""
        val error = assertThrows(APIError.Conflict::class.java) {
            HttpTransport(AppEnvironment.LOCAL).validate(409, body, reportUnauthorized = false)
        }
        assertEquals("MATCH_FULL", error.code)
        assertEquals("El partido está lleno", error.message)
    }

    @Test fun onlyMissingResourcesBecomeNotFound() {
        val transport = HttpTransport(AppEnvironment.LOCAL)
        fun body(code: String) = """{ "http_status": 404, "error_code": "$code", "error_description": "x" }"""
        assertThrows(APIError.NotFound::class.java) { transport.validate(404, body("MATCH_NOT_FOUND"), false) }
        val error = assertThrows(APIError.Conflict::class.java) { transport.validate(404, body("NOT_REGISTERED"), false) }
        assertEquals("NOT_REGISTERED", error.code)
    }

    @Test fun playerAdditionsAndLegacyDefault() {
        val json = JSONObject("""{ "id":"p1", "user_id":"u1", "name":"Diego", "position":"forward", "secondary_position":null, "wins":2, "losses":1, "total_games":3, "goals_scored":4, "performance":82.0, "age":30, "photo_url":null, "win_rate_percent":67 }""")
        assertEquals(67, client.run { json.toPlayer() }!!.winRatePercent)
        json.remove("win_rate_percent")
        assertEquals(0, client.run { json.toPlayer() }!!.winRatePercent)
    }

    @Test fun statusesAreNotJoinableWhenCancelledOrUnknown() {
        assertEquals(MatchStatus.CANCELLED, MatchStatus.fromApi("cancelled"))
        assertEquals(MatchStatus.UNKNOWN, MatchStatus.fromApi("future_status"))
        assertNotEquals(MatchStatus.CREATED, MatchStatus.fromApi("future_status"))
    }

    @Test fun otherContractExamples() {
        val config = JSONObject("""{ "features": { "payments": false, "password_recovery": true } }""").toAppConfig()
        assertTrue(config.features.passwordRecovery)
        assertFalse(JSONObject("{}").toAppConfig().features.passwordRecovery)
        val preview = JSONObject("""{ "teams": [ { "team_id": "t-a", "average_level": 75.1 }, { "team_id": "t-b", "average_level": 77.2 } ], "balance": { "percent": 98, "label": "even" } }""").toTeamsPreview()
        assertEquals(98, preview.balance.percent)
        assertEquals(75.1, preview.teams.first().averageLevel!!, 0.0)
        val method = JSONObject("""{ "kind": "yape", "phone": "987654321", "display_name": "Diego I.", "enabled": true, "updated_at": "2026-12-08T15:00:00Z" }""").toPaymentMethod()
        assertTrue(method.enabled)
        val setup = JSONObject("""{ "court_total_cents": 14000, "fee_per_player_cents": 1000, "currency": "PEN", "methods": [ { "kind": "yape", "phone": "987654321", "display_name": "Diego I." } ], "has_payments_at_previous_fee": false }""").toPaymentSetup()
        assertEquals(14000, setup.courtTotalCents)
        val payment = JSONObject("""{ "status": "reported", "amount_cents": 1000, "reported_at": "2026-12-08T16:00:00Z", "confirmed_at": null }""").toMyPayment()
        assertNull(payment.confirmedAt)
        val status = JSONObject("""{ "currency": "PEN", "court_total_cents": 14000, "fee_per_player_cents": 1000, "collected_cents": 9000, "confirmed_count": 9, "reported_count": 1, "registered_count": 14, "items": [ { "player_id": "p-luis", "name": "Luis Ugarte", "status": "pending", "amount_cents": null, "reported_at": null, "confirmed_at": null, "refund_pending": false } ] }""").toPaymentStatus()
        assertNull(status.items.single().amountCents)
        assertEquals(9000, status.collectedCents)
        val waitlist = JSONObject("""{ "match_id": "6b0c...", "position": 2, "waitlist_count": 2 }""").toWaitlistEntry()
        assertEquals(2, waitlist.position)
    }
}
