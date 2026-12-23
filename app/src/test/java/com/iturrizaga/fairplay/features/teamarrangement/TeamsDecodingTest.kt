package com.iturrizaga.fairplay.features.teamarrangement

import com.iturrizaga.fairplay.core.network.AppEnvironment
import com.iturrizaga.fairplay.core.network.HttpCoreAPI
import com.iturrizaga.fairplay.core.network.HttpTransport
import org.json.JSONObject
import com.iturrizaga.fairplay.core.network.teams.toTeamsPreview
import org.junit.Assert.*
import org.junit.Test

class TeamsDecodingTest {
    // MatchRead example in the contract, shared by GET /matches/{id} and POST /matches/{id}/teams.
    private fun example() = JSONObject("""{
      "id":"6b0c...", "name":"Jueves de pichanga", "date":"2026-12-11T01:30:00Z",
      "location":"Cancha Los Pinos, Surco", "match_type":"futbol_7", "num_teams":2,
      "status":"created", "finished_at":null, "max_players":14, "registered_count":12,
      "registered_players":[{"user_id":"a1..", "player_id":"p1..", "name":"Diego Iturrizaga", "position":"forward", "secondary_position":"midfielder", "performance":82.0}],
      "teams":[], "slug":"k3V9xQ2mPa", "share_url":"https://convocados.pe/m/k3V9xQ2mPa",
      "spots_left":2, "min_players_to_arrange":14, "waitlist_count":0,
      "viewer":{"is_registered":true,"waitlist_position":null,"result":null}, "balance":null,
      "payment":{"currency":"PEN","fee_per_player_cents":1000,"methods":[{"kind":"yape","phone":"987654321","display_name":"Diego I."}],"my_status":"pending","summary":null}
    }""")
    private val api = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL))

    @Test fun `17-1 GET match decodes contract example`() {
        val match = api.run { example().toMatch() }
        assertEquals(14, match.minPlayersToArrange)
        assertEquals(82.0, match.registeredPlayers.single().performance, 0.0)
        assertNull(match.balance)
    }

    @Test fun `18-1 POST teams decodes MatchRead contract example`() {
        val json = example().put("status", "ready")
            .put("balance", JSONObject("""{"percent":98,"label":"even"}"""))
            .put("teams", org.json.JSONArray("""[{"id":"t-a","name":"Equipo A","score":null,"result":null,"average_level":75.1,"members":[{"id":"m1","player_id":"p1..","player_name":"Diego Iturrizaga","assigned_position":"forward","goals_scored":0,"position":"forward","performance":82.0}]}]"""))
        val match = api.run { json.toMatch() }
        assertEquals(98, match.balance?.percent)
        assertEquals("even", match.balance?.label)
        assertEquals(75.1, match.teams.single().averageLevel!!, 0.0)
        assertEquals("Diego Iturrizaga", match.teams.single().members.single().playerName)
    }
    @Test fun `19-1 POST preview decodes contract example`() {
        val preview = JSONObject("""{ "teams": [ { "team_id": "t-a", "average_level": 75.1 }, { "team_id": "t-b", "average_level": 77.2 } ], "balance": { "percent": 98, "label": "even" } }""").toTeamsPreview()
        assertEquals(98, preview.balance.percent)
        assertEquals(77.2, preview.teams[1].averageLevel!!, 0.0)
    }

    // Both mutation endpoints return the contract's MatchRead example.
    @Test fun `19-2 PATCH teams decodes contract MatchRead`() {
        assertEquals("6b0c...", api.run { example().toMatch() }.id)
    }
    @Test fun `19-3 DELETE player decodes contract MatchRead`() {
        assertEquals(12, api.run { example().toMatch() }.registeredCount)
    }
}
