package com.iturrizaga.fairplay.features.matchcreation

import com.iturrizaga.fairplay.core.network.AppEnvironment
import com.iturrizaga.fairplay.core.network.HttpCoreAPI
import com.iturrizaga.fairplay.core.network.HttpTransport
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class MatchCreationDecodingTest {
    private fun contractMatch() = JSONObject("""{
          "id": "6b0c...", "name": "Jueves de pichanga", "date": "2026-12-11T01:30:00Z",
          "location": "Cancha Los Pinos, Surco", "match_type": "futbol_7", "num_teams": 2,
          "status": "created", "finished_at": null, "max_players": 14, "registered_count": 12,
          "registered_players": [
            { "user_id": "a1..", "player_id": "p1..", "name": "Diego Iturrizaga", "position": "forward",
              "secondary_position": "midfielder", "performance": 82.0 }
          ],
          "teams": [],
          "slug": "k3V9xQ2mPa", "share_url": "https://convocados.pe/m/k3V9xQ2mPa",
          "spots_left": 2, "min_players_to_arrange": 14, "waitlist_count": 0,
          "viewer": { "is_registered": true, "waitlist_position": null, "result": null },
          "balance": null,
          "payment": {
            "currency": "PEN", "fee_per_player_cents": 1000,
            "methods": [ { "kind": "yape", "phone": "987654321", "display_name": "Diego I." } ],
            "my_status": "pending", "summary": null
          }
        }""")

    @Test fun `NP-08 POST matches decodes contract MatchRead example`() {
        val response = contractMatch()
        val match = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL)).run { response.toMatch() }
        assertEquals("https://convocados.pe/m/k3V9xQ2mPa", match.shareUrl)
        assertEquals("Jueves de pichanga", match.name)
        assertEquals(14, match.maxPlayers)
    }
    @Test fun `NP-12 GET matches decodes contract MatchRead example`() {
        val response = org.json.JSONArray().put(contractMatch().apply { getJSONObject("payment").put("methods", JSONObject.NULL) })
        val match = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL)).run { response.getJSONObject(0).toMatch() }
        assertEquals("k3V9xQ2mPa", match.slug)
        assertEquals(true, match.viewer.isRegistered)
        assertEquals(null, match.payment?.methods)
    }

    @Test fun `MC-11 GET match decodes contract MatchRead example`() {
        val match = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL)).run { contractMatch().toMatch() }
        assertEquals("6b0c...", match.id)
        assertEquals("k3V9xQ2mPa", match.slug)
    }

    @Test fun `MC-11 GET match by slug decodes contract MatchRead example`() {
        val match = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL)).run { contractMatch().toMatch() }
        assertEquals("k3V9xQ2mPa", match.slug)
        assertEquals("6b0c...", match.id)
    }

}
