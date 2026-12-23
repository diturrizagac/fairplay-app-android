package com.iturrizaga.fairplay.fakes

import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.network.APIError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ContractFakeWaitlistTest {
    @Test fun `15-1 15-2 15-3 join idempotently leave and promote`() = runBlocking {
        val client = ContractFakeAPIClient()
        val organizer = client.backend.user
        client.signup("queue@example.com", "password", "Queue")
        client.createPlayerProfile(PlayerPosition.MIDFIELDER, null, 0)
        val player = client.backend.user
        assertEquals(1, client.joinWaitlist("match-4").position)
        assertEquals(1, client.joinWaitlist("match-4").waitlistCount)
        assertEquals(1, client.getMatch("match-4").viewer.waitlistPosition)
        client.leaveWaitlist("match-4")
        client.leaveWaitlist("match-4")
        assertNull(client.getMatch("match-4").viewer.waitlistPosition)
        client.joinWaitlist("match-4")
        client.backend.user = organizer
        client.unregisterFromMatch("match-4")
        client.backend.user = player
        assertTrue(client.getMatch("match-4").viewer.isRegistered)
        assertNull(client.getMatch("match-4").viewer.waitlistPosition)
    }

    @Test fun `15-1 open match reports MATCH_NOT_FULL`() = runBlocking {
        val client = ContractFakeAPIClient()
        try {
            client.joinWaitlist("match-1")
            fail("Expected conflict")
        } catch (e: APIError.Conflict) {
            assertEquals("MATCH_NOT_FULL", e.code)
        }
    }
}
