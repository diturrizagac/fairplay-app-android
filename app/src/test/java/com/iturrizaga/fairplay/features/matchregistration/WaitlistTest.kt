package com.iturrizaga.fairplay.features.matchregistration

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState
import com.iturrizaga.fairplay.core.app.mediators.matchCallMediator
import com.iturrizaga.fairplay.core.models.WaitlistEntry
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.core.network.toWaitlistEntry
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.makeMatch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class WaitlistTest {
    @Test fun `15-1 POST decodes contract example`() {
        val entry = JSONObject("""{ "match_id": "6b0c...", "position": 2, "waitlist_count": 2 }""").toWaitlistEntry()
        assertEquals(WaitlistEntry("6b0c...", 2, 2), entry)
    }

    @Test fun `15-3 DELETE accepts contract 204 empty body`() {
        com.iturrizaga.fairplay.core.network.HttpTransport(com.iturrizaga.fairplay.core.network.AppEnvironment.LOCAL)
            .validate(204, "", reportUnauthorized = false)
    }

    @Test fun `15-3 reload displays promoted registration`() {
        val match = makeMatch().copy(spotsLeft = 0, viewer = com.iturrizaga.fairplay.core.models.MatchViewer(waitlistPosition = 1))
        val initial = MatchRegistrationState(match = match)
        val loading = matchRegistrationReducer(initial, MatchRegistrationAction.Reload("load"))
        val promoted = match.copy(viewer = com.iturrizaga.fairplay.core.models.MatchViewer(isRegistered = true))
        val loaded = matchRegistrationReducer(loading, MatchRegistrationAction.LoadSuccess("load", promoted))
        assertEquals(MatchCallButton.REGISTERED, presentMatchCall(loaded.match!!, loaded.match!!.viewer.isRegistered, false).button)
    }

    @Test fun `15-2 duplicate tap join success and leave`() = runBlocking {
        var joins = 0
        var leaves = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun joinWaitlist(matchId: String): WaitlistEntry {
                joins++
                return WaitlistEntry(matchId, 2, 2)
            }
            override suspend fun leaveWaitlist(matchId: String) { leaves++ }
        }
        val initial = MatchRegistrationState(match = makeMatch().copy(spotsLeft = 0))
        val join = MatchRegistrationAction.WaitlistRequest(true, "one")
        val busy = matchRegistrationReducer(initial, join)
        val duplicate = MatchRegistrationAction.WaitlistRequest(true, "two")
        assertEquals(busy, matchRegistrationReducer(busy, duplicate))
        assertTrue(matchRegistrationEffect(busy, duplicate, client).isEmpty())
        val joined = matchRegistrationReducer(busy, matchRegistrationEffect(busy, join, client).single())
        assertEquals(2, joined.match!!.viewer.waitlistPosition)
        assertEquals(2, joined.match!!.waitlistCount)
        val leave = MatchRegistrationAction.WaitlistRequest(false, "three")
        val leaving = matchRegistrationReducer(joined, leave)
        val left = matchRegistrationReducer(leaving, matchRegistrationEffect(leaving, leave, client).single())
        assertNull(left.match!!.viewer.waitlistPosition)
        assertEquals(1, left.match!!.waitlistCount)
        assertEquals(1, joins)
        assertEquals(1, leaves)
    }

    @Test fun `15-3 leave failure retries leave without losing position`() = runBlocking {
        var calls = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun leaveWaitlist(matchId: String) {
                calls++
                if (calls == 1) throw java.io.IOException("offline")
            }
        }
        val match = makeMatch().copy(viewer = com.iturrizaga.fairplay.core.models.MatchViewer(waitlistPosition = 2), waitlistCount = 2)
        val first = MatchRegistrationAction.WaitlistRequest(false, "one")
        val busy = matchRegistrationReducer(MatchRegistrationState(match = match), first)
        val failed = matchRegistrationReducer(busy, matchRegistrationEffect(busy, first, client).single())
        assertEquals(false, failed.waitlistErrorJoin)
        assertEquals(match, failed.match)
        val retry = MatchRegistrationAction.WaitlistRequest(false, "two")
        val retrying = matchRegistrationReducer(failed, retry)
        val left = matchRegistrationReducer(retrying, matchRegistrationEffect(retrying, retry, client).single())
        assertNull(left.match!!.viewer.waitlistPosition)
        assertEquals(2, calls)
    }

    @Test fun `15-2 failures retry the same operation and conflict reloads`() = runBlocking {
        val calls = mutableListOf<String>()
        var code = "OTHER"
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun joinWaitlist(matchId: String): WaitlistEntry {
                calls.add(matchId)
                throw APIError.Conflict("failed", code)
            }
        }
        val initial = MatchRegistrationState(match = makeMatch().copy(spotsLeft = 0))
        val first = MatchRegistrationAction.WaitlistRequest(true, "one")
        val busy = matchRegistrationReducer(initial, first)
        val failure = matchRegistrationEffect(busy, first, client).single() as MatchRegistrationAction.WaitlistFailure
        val failed = matchRegistrationReducer(busy, failure)
        assertEquals(true, failed.waitlistErrorJoin)
        assertEquals(initial.match, failed.match)
        val retry = MatchRegistrationAction.WaitlistRequest(true, "two")
        val retrying = matchRegistrationReducer(failed, retry)
        code = "MATCH_NOT_FULL"
        val conflict = matchRegistrationEffect(retrying, retry, client).single() as MatchRegistrationAction.WaitlistFailure
        val conflictState = matchRegistrationReducer(retrying, conflict)
        assertNull(conflictState.waitlistErrorJoin)
        assertTrue(matchCallMediator(AppState(matchRegistration = conflictState), AppAction.MatchRegistration(conflict)).single() is AppAction.MatchRegistration)
        assertEquals(listOf(initial.match!!.id, initial.match!!.id), calls)
        assertNotEquals(failure.eventId, conflict.eventId)
    }

    @Test fun `15-2 a match that changed is reloaded without a retry banner`() {
        waitlistOutdatedErrors.forEach { code ->
            val busy = matchRegistrationReducer(MatchRegistrationState(match = makeMatch().copy(spotsLeft = 0)), MatchRegistrationAction.WaitlistRequest(true, "one"))
            val failure = MatchRegistrationAction.WaitlistFailure("one", true, code)
            val failed = matchRegistrationReducer(busy, failure)
            assertNull(failed.waitlistErrorJoin)
            val next = matchCallMediator(AppState(matchRegistration = failed), AppAction.MatchRegistration(failure)).single() as AppAction.MatchRegistration
            assertTrue(next.action is MatchRegistrationAction.Reload)
        }
    }

    @Test fun `15-3 leaving after being promoted shows the spot`() = runBlocking {
        val waiting = makeMatch().copy(spotsLeft = 0, waitlistCount = 1, viewer = com.iturrizaga.fairplay.core.models.MatchViewer(waitlistPosition = 1))
        val promoted = waiting.copy(waitlistCount = 0, viewer = com.iturrizaga.fairplay.core.models.MatchViewer(isRegistered = true))
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun leaveWaitlist(matchId: String) = Unit
            override suspend fun getMatch(matchId: String) = promoted
        }
        val leave = MatchRegistrationAction.WaitlistRequest(false, "one")
        val busy = matchRegistrationReducer(MatchRegistrationState(match = waiting), leave)
        val left = matchRegistrationReducer(busy, matchRegistrationEffect(busy, leave, client).single())
        assertEquals(MatchCallButton.REGISTERED, presentMatchCall(left.match!!, left.match!!.viewer.isRegistered, false).button)
    }

    @Test fun `15-2 closed match and missing profile are explained, not retried`() {
        for ((code, expected) in listOf("MATCH_DATE_IN_PAST" to RegistrationErrorPresentation.CLOSED, "INVALID_MATCH_STATE" to RegistrationErrorPresentation.CLOSED, "PLAYER_PROFILE_REQUIRED" to RegistrationErrorPresentation.PROFILE)) {
            val busy = matchRegistrationReducer(MatchRegistrationState(match = makeMatch().copy(spotsLeft = 0)), MatchRegistrationAction.WaitlistRequest(true, "one"))
            val failed = matchRegistrationReducer(busy, MatchRegistrationAction.WaitlistFailure("one", true, code))
            assertEquals(expected, presentRegistrationError(failed.error))
            assertNull(failed.waitlistErrorJoin)
            assertNull(failed.waitlistRequestId)
        }
    }
}
