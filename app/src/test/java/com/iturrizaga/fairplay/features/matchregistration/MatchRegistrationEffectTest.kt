package com.iturrizaga.fairplay.features.matchregistration

import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.makeMatch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class MatchRegistrationEffectTest {
    @Test fun `14-1 14-2 duplicate submit sends only the accepted request`() = runBlocking {
        var calls = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun registerForMatch(matchId: String) { calls++ }
        }
        val first = MatchRegistrationAction.Confirm("one")
        val busy = matchRegistrationReducer(MatchRegistrationState(match = makeMatch()), first)
        assertTrue(matchRegistrationEffect(busy, MatchRegistrationAction.Confirm("two"), client).isEmpty())
        val result = matchRegistrationEffect(busy, first, client).single() as MatchRegistrationAction.ConfirmSuccess
        assertTrue(result.match.viewer.isRegistered)
        assertEquals(1, calls)
    }

    @Test fun `14-3 retry and server errors preserve the match`() = runBlocking {
        val match = makeMatch()
        var code = "MATCH_FULL"
        var calls = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun registerForMatch(matchId: String) { calls++; throw APIError.Conflict("error", code) }
        }
        for (error in listOf("MATCH_FULL", "PLAYER_PROFILE_REQUIRED", "INVALID_MATCH_STATE", "MATCH_DATE_IN_PAST", "OTHER")) {
            code = error
            val action = MatchRegistrationAction.Confirm(error)
            val state = matchRegistrationReducer(MatchRegistrationState(match = match), action)
            val failure = matchRegistrationEffect(state, action, client).single() as MatchRegistrationAction.ConfirmFailure
            assertEquals(error, failure.error)
            assertEquals(match, matchRegistrationReducer(state, failure).match)
        }
        assertEquals(5, calls)
    }

    @Test fun `14-2 already registered counts as success`() = runBlocking {
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun registerForMatch(matchId: String) { throw APIError.Conflict("error", "ALREADY_REGISTERED") }
        }
        val action = MatchRegistrationAction.Confirm("one")
        val state = matchRegistrationReducer(MatchRegistrationState(match = makeMatch()), action)
        assertTrue(matchRegistrationEffect(state, action, client).single() is MatchRegistrationAction.ConfirmSuccess)
    }

    @Test fun `16-1 16-2 duplicate dropout is ignored and not registered succeeds`() = runBlocking {
        var calls = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun unregisterFromMatch(matchId: String) { calls++; throw APIError.Conflict("error", "NOT_REGISTERED") }
        }
        val first = MatchRegistrationAction.Unregister("one")
        val busy = matchRegistrationReducer(MatchRegistrationState(match = makeMatch()), first)
        assertEquals(busy, matchRegistrationReducer(busy, MatchRegistrationAction.Unregister("two")))
        assertTrue(matchRegistrationEffect(busy, MatchRegistrationAction.Unregister("two"), client).isEmpty())
        assertTrue(matchRegistrationEffect(busy, first, client).single() is MatchRegistrationAction.UnregisterSuccess)
        assertEquals(1, calls)
    }

    @Test fun `16-2 failure allows retry of the same match`() = runBlocking {
        val match = makeMatch()
        val ids = mutableListOf<String>()
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun unregisterFromMatch(matchId: String) { ids.add(matchId); throw APIError.ServerError(500) }
        }
        val first = MatchRegistrationAction.Unregister("one")
        val busy = matchRegistrationReducer(MatchRegistrationState(match = match), first)
        val failed = matchRegistrationReducer(busy, matchRegistrationEffect(busy, first, client).single())
        assertTrue(failed.unregisterError)
        val retry = MatchRegistrationAction.Unregister("two")
        matchRegistrationEffect(matchRegistrationReducer(failed, retry), retry, client)
        assertEquals(listOf(match.id, match.id), ids)
    }
}
