package com.iturrizaga.fairplay.features.matches

import com.iturrizaga.fairplay.core.network.AppEnvironment
import com.iturrizaga.fairplay.core.network.HttpCoreAPI
import com.iturrizaga.fairplay.core.network.HttpTransport
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test

class MatchListDecodingTest {
    @Test fun `07-1 list endpoint decodes contract example`() {
        // MatchRead from the contract, with methods null as required in list responses.
        val response = JSONArray("""[{
          "id":"6b0c...", "name":"Jueves de pichanga", "date":"2026-12-11T01:30:00Z",
          "location":"Cancha Los Pinos, Surco", "match_type":"futbol_7", "num_teams":2,
          "status":"created", "finished_at":null, "max_players":14, "registered_count":12,
          "registered_players":[{"user_id":"a1..","player_id":"p1..","name":"Diego Iturrizaga","position":"forward","secondary_position":"midfielder","performance":82.0}],
          "teams":[], "slug":"k3V9xQ2mPa", "share_url":"https://convocados.pe/m/k3V9xQ2mPa",
          "spots_left":2, "min_players_to_arrange":14, "waitlist_count":0,
          "viewer":{"is_registered":true,"waitlist_position":null,"result":null}, "balance":null,
          "payment":{"currency":"PEN","fee_per_player_cents":1000,"methods":null,"my_status":"pending","summary":null}
        }]""")
        val api = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL))
        val match = api.run { response.getJSONObject(0).toMatch() }
        assertEquals(2, match.spotsLeft)
        assertTrue(match.viewer.isRegistered)
        assertEquals("https://convocados.pe/m/k3V9xQ2mPa", match.shareUrl)
        assertEquals(1000, match.payment?.feePerPlayerCents)
        assertNull(match.payment?.methods)
    }
}
