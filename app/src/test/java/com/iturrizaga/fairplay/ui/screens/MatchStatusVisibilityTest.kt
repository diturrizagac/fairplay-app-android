package com.iturrizaga.fairplay.ui.screens

import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.features.matchregistration.presentMatchCall
import com.iturrizaga.fairplay.features.matches.MatchListFilter
import com.iturrizaga.fairplay.features.matches.MatchListState
import com.iturrizaga.fairplay.support.makeMatch
import org.junit.Assert.*
import org.junit.Test

class MatchStatusVisibilityTest {
    @Test fun historyAndArrangementExcludeCancelledAndUnknown() {
        val matches = MatchStatus.entries.map { makeMatch(it.name).copy(status = it) }
        val history = MatchListState(matches = matches, filter = MatchListFilter.HISTORY).visibleMatches
        assertEquals(listOf(MatchStatus.FINISHED), history.map { it.status })
        assertFalse(presentMatchCall(makeMatch(status = MatchStatus.CANCELLED), false, true).canArrange)
        assertFalse(presentMatchCall(makeMatch(status = MatchStatus.UNKNOWN), false, true).canArrange)
        assertTrue(presentMatchCall(makeMatch(status = MatchStatus.CREATED), false, true).canArrange)
        assertTrue(presentMatchCall(makeMatch(status = MatchStatus.READY), false, true).canArrange)
    }
}
