package com.iturrizaga.fairplay.features.players

import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.AppEnvironment
import com.iturrizaga.fairplay.core.network.HttpCoreAPI
import com.iturrizaga.fairplay.core.network.HttpTransport
import com.iturrizaga.fairplay.support.FakeAPIClient
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test

class PlayerListTest {
    private val player = Player("1", "u1", "José Pérez", PlayerPosition.FORWARD, PlayerPosition.MIDFIELDER, 21, 13, 34, 21, 79.6, 28, winRatePercent = 62)

    @Test fun `27-1 27-2 27-5 27-6 list loading failure and retry preserve data and search`() = runBlocking {
        val client = FakeAPIClient()
        val initial = PlayerListState()
        val begin = playerListEffect(initial, PlayerListAction.OnTask, client).single() as PlayerListAction.BeginFetch
        var state = playerListReducer(initial, begin)
        assertTrue(state.isLoading)
        assertEquals(PlayerListContent.LOADING, playerListContent(state, emptyList()))
        assertTrue(playerListEffect(state, PlayerListAction.Refresh, client).isEmpty())
        val duplicate = PlayerListAction.BeginFetch()
        state = playerListReducer(state, duplicate)
        assertTrue(playerListEffect(state, duplicate, client).isEmpty())
        state = playerListReducer(state, PlayerListAction.FetchSuccess(begin, listOf(player)))
        state = playerListReducer(state, PlayerListAction.SetQuery("Jose"))
        val retry = playerListEffect(state, PlayerListAction.Refresh, client).single() as PlayerListAction.BeginFetch
        state = playerListReducer(state, retry)
        state = playerListReducer(state, PlayerListAction.FetchFailure(retry, "offline"))
        assertEquals(listOf(player), state.players)
        assertEquals("Jose", state.query)
        assertTrue(state.loaded)
        assertNotNull(state.error)
        assertEquals(PlayerListContent.LIST, playerListContent(state, listOf(player)))
        assertTrue(playerListEffect(state, PlayerListAction.Refresh, client).single() is PlayerListAction.BeginFetch)
        val firstFailure = playerListReducer(playerListReducer(initial, begin), PlayerListAction.FetchFailure(begin, "offline"))
        assertFalse(firstFailure.loaded)
        assertNotNull(firstFailure.error)
        assertEquals(PlayerListContent.ERROR, playerListContent(firstFailure, emptyList()))
    }

    @Test fun `27-1 a late answer never fills the list of another session`() {
        val begin = PlayerListAction.BeginFetch()
        val reset = playerListReducer(playerListReducer(PlayerListState(), begin), PlayerListAction.Reset)
        assertEquals(reset, playerListReducer(reset, PlayerListAction.FetchSuccess(begin, listOf(player))))
        assertEquals(reset, playerListReducer(reset, PlayerListAction.FetchFailure(begin, "offline")))
    }

    @Test fun `29-2 a reload that was already running does not undo a saved profile`() {
        val begin = PlayerListAction.BeginFetch()
        val busy = playerListReducer(PlayerListState(players = listOf(player), loaded = true), begin)
        val saved = player.copy(position = PlayerPosition.GOALKEEPER)
        val state = playerListReducer(busy, PlayerListAction.PlayerSaved(saved))
        assertEquals(listOf(saved), playerListReducer(state, PlayerListAction.FetchSuccess(begin, listOf(player))).players)
    }

    @Test fun `27-3 27-4 search ignores case and accents`() {
        assertEquals(listOf(player), filteredPlayers(listOf(player), "JOSE pere"))
        assertTrue(filteredPlayers(listOf(player), "missing").isEmpty())
        assertEquals(PlayerListContent.NO_RESULTS, playerListContent(PlayerListState(players = listOf(player), loaded = true, isLoading = false), emptyList()))
        assertEquals(PlayerListContent.EMPTY, playerListContent(PlayerListState(loaded = true, isLoading = false), emptyList()))
        assertEquals(listOf(player), filteredPlayers(listOf(player), ""))
    }

    @Test fun `28-1 level rounds and server win rate remains unchanged`() {
        assertEquals(80, playerLevel(player))
        assertEquals(62, player.winRatePercent)
    }

    @Test fun `27-1 player list decodes representative player payload`() {
        // The frozen contract describes win_rate_percent but contains no PlayerRead JSON example.
        val response = JSONArray("""[{"id":"1","user_id":"u1","name":"José Pérez","position":"forward","secondary_position":"midfielder","wins":21,"losses":13,"total_games":34,"goals_scored":21,"performance":79.6,"age":28,"photo_url":null,"win_rate_percent":62}]""")
        val api = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL))
        val decoded = api.run { response.getJSONObject(0).toPlayer() }!!
        assertEquals(player, decoded)
    }

    @Test fun `28-1 28-2 detail loads retries and ignores stale responses`() = runBlocking {
        var calls = 0
        var fail = true
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun getPlayer(playerId: String): Player {
                calls++
                assertEquals(player.id, playerId)
                if (fail) throw java.io.IOException("offline")
                return player
            }
        }
        val load = PlayerDetailAction.Load(player)
        var state = playerDetailReducer(PlayerDetailState(), load)
        assertTrue(state.isLoading)
        val request = playerDetailEffect(state, load, client).single() as PlayerDetailAction.BeginFetch
        state = playerDetailReducer(state, request)
        val duplicate = PlayerDetailAction.BeginFetch(player.id)
        state = playerDetailReducer(state, duplicate)
        assertTrue(playerDetailEffect(state, duplicate, client).isEmpty())
        assertTrue(playerDetailEffect(state, PlayerDetailAction.Retry, client).isEmpty())
        val failure = playerDetailEffect(state, request, client).single()
        state = playerDetailReducer(state, failure)
        assertTrue(state.error)
        assertEquals(player, state.player)
        val retry = playerDetailEffect(state, PlayerDetailAction.Retry, client).single() as PlayerDetailAction.BeginFetch
        state = playerDetailReducer(state, retry)
        fail = false
        val success = playerDetailEffect(state, retry, client).single()
        assertEquals(PlayerDetailState(), playerDetailReducer(PlayerDetailState(), success))
        state = playerDetailReducer(state, success)
        assertEquals(player, state.player)
        assertFalse(state.isLoading)
        assertFalse(state.error)
        assertEquals(2, calls)
    }

    @Test fun `28-1 detail decodes representative player payload`() {
        // PlayerRead has no complete example in the frozen contract.
        val json = org.json.JSONObject("""{"id":"1","user_id":"u1","name":"José Pérez","position":"forward","secondary_position":"midfielder","wins":21,"losses":13,"total_games":34,"goals_scored":21,"performance":79.6,"age":28,"photo_url":null,"win_rate_percent":62}""")
        val api = HttpCoreAPI(HttpTransport(AppEnvironment.LOCAL))
        assertEquals(player, api.run { json.toPlayer() })
    }

}
