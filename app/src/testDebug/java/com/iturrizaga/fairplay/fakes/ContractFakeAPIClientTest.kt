package com.iturrizaga.fairplay.fakes

import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.features.deeplink.slugFromUrl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ContractFakeAPIClientTest {
    @Test fun fixtureAndMutations() = runBlocking {
        val client = ContractFakeAPIClient()
        val matches = client.fetchMatches()
        assertEquals(14, client.fetchPlayers().size)
        assertEquals(9, matches.size)
        assertTrue(matches.any { it.isFull && it.status == MatchStatus.CREATED })
        assertTrue(matches.any { it.status == MatchStatus.READY && it.teams.isNotEmpty() })
        assertTrue(matches.any { it.status == MatchStatus.FINISHED })
        assertTrue(matches.any { it.status == MatchStatus.CANCELLED })
        val match = matches.first { it.registeredCount == 0 }
        assertEquals(match.slug, slugFromUrl(match.shareUrl))
        assertEquals(match, client.fetchMatchBySlug(match.slug))
        assertEquals(1000, match.payment?.feePerPlayerCents)
        client.registerForMatch(match.id)
        assertEquals(1, client.getMatch(match.id).registeredCount)
        client.unregisterFromMatch(match.id)
        assertEquals(0, client.getMatch(match.id).registeredCount)
    }
}
