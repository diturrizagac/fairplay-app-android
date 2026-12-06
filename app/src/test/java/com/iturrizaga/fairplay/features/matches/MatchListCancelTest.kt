package com.iturrizaga.fairplay.features.matches

import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.makeMatch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatchListCancelTest {
    @Test fun cancelEffect_cancelsMatchAndUpdatesList() = runBlocking<Unit> {
        val cancelled = makeMatch("m1", status = MatchStatus.FINISHED)
        val client = FakeAPIClient().apply { cancelMatchResult = Result.success(cancelled) }
        val actions = matchListEffect(MatchListState(), MatchListAction.CancelMatch("m1"), client)
        assertEquals("m1", client.cancelledMatchId)
        assertEquals(listOf<MatchListAction>(MatchListAction.UpdateMatch(cancelled)), actions)
    }

    @Test fun cancelEffect_failureReportsError() = runBlocking<Unit> {
        val client = FakeAPIClient().apply { cancelMatchResult = Result.failure(IllegalStateException("Solo se pueden cancelar partidos abiertos.")) }
        val actions = matchListEffect(MatchListState(), MatchListAction.CancelMatch("m1"), client)
        assertEquals(listOf<MatchListAction>(MatchListAction.CancelMatchFailure("Solo se pueden cancelar partidos abiertos.")), actions)
    }

    @Test fun cancelFailure_setsErrorMessage() {
        val state = matchListReducer(MatchListState(isLoading = false), MatchListAction.CancelMatchFailure("boom"))
        assertEquals("boom", state.error)
        assertNull(matchListReducer(state, MatchListAction.Reset).error)
    }
}
