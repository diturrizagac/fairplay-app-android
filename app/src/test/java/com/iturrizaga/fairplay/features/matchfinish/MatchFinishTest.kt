package com.iturrizaga.fairplay.features.matchfinish

import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.makeMatch
import com.iturrizaga.fairplay.support.makeTeam
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class MatchFinishTest {
    private val match = makeMatch(status = MatchStatus.READY, teams = listOf(makeTeam("a", listOf("p1", "p2")), makeTeam("b", listOf("p3"))))
    private fun loaded() = matchFinishReducer(MatchFinishState(), MatchFinishAction.Load(match))

    @Test fun `23-1 score limits and navigation`() {
        var state = loaded()
        assertEquals(0, state.score("a"))
        assertFalse(state.canDecreaseScore("a"))
        state = matchFinishReducer(state, MatchFinishAction.SetScore("a", 100))
        assertEquals(99, state.score("a"))
        assertFalse(state.canIncreaseScore("a"))
        state = matchFinishReducer(state, MatchFinishAction.Next)
        assertTrue(state.scorersStep)
        assertFalse(matchFinishReducer(state, MatchFinishAction.Back).scorersStep)
        assertNull(matchFinishReducer(state, MatchFinishAction.Cancel).match)
    }

    @Test fun `24-1 assignments are capped and cleared when score falls below them`() {
        var state = matchFinishReducer(loaded(), MatchFinishAction.SetScore("a", 2))
        state = matchFinishReducer(state, MatchFinishAction.SetGoals("a", "p1", 2))
        assertEquals(FinishAssignment.COMPLETE, state.assignment("a"))
        assertTrue(state.showScorers("a"))
        assertFalse(state.showScorers("b"))
        assertFalse(state.canAddGoal("a"))
        state = matchFinishReducer(state, MatchFinishAction.SetGoals("a", "p2", 1))
        assertEquals(0, state.goals("a", "p2"))
        state = matchFinishReducer(state, MatchFinishAction.SetScore("a", 1))
        assertEquals(0, state.goalsSum("a"))
        assertEquals(FinishAssignment.OWN_GOALS, state.assignment("a"))
    }

    @Test fun `24-2 only first tap sends the scores and goals`() = runBlocking {
        var state = matchFinishReducer(loaded(), MatchFinishAction.SetScore("a", 2))
        state = matchFinishReducer(state, MatchFinishAction.SetGoals("a", "p1", 2))
        assertEquals(FinishSaveLabel.SAVE, state.saveLabel)
        val submit = MatchFinishAction.Submit()
        state = matchFinishReducer(state, submit)
        assertTrue(state.isSubmitting)
        assertEquals(FinishSaveLabel.SAVING, state.saveLabel)
        assertFalse(state.canSubmit)
        val second = MatchFinishAction.Submit()
        state = matchFinishReducer(state, second)
        val client = FakeAPIClient()
        assertTrue(matchFinishEffect(state, second, client).isEmpty())
        assertNull(client.finishedWith)
        assertTrue(matchFinishEffect(state, submit, client).single() is MatchFinishAction.SubmitSuccess)
        assertEquals(2, client.finishedWith!!.first().playerGoals["p1"])
    }

    @Test fun `24-3 24-4 effects classify failures`() = runBlocking {
        val action = MatchFinishAction.Submit()
        val state = matchFinishReducer(loaded(), action)
        val client = FakeAPIClient()
        client.finishError = com.iturrizaga.fairplay.core.network.APIError.NetworkFailure(java.io.IOException())
        assertEquals("OFFLINE", (matchFinishEffect(state, action, client).single() as MatchFinishAction.SubmitFailure).error)
        client.finishError = com.iturrizaga.fairplay.core.network.APIError.ServerError(500)
        assertEquals("FAILED", (matchFinishEffect(state, action, client).single() as MatchFinishAction.SubmitFailure).error)
        client.finishError = com.iturrizaga.fairplay.core.network.APIError.Conflict("conflict", "INVALID_MATCH_STATE")
        assertEquals("CONFLICT", (matchFinishEffect(state, action, client).single() as MatchFinishAction.SubmitFailure).error)
    }

    @Test fun `24-3 24-4 failure retains inputs and retry repeats request`() = runBlocking {
        var state = matchFinishReducer(loaded(), MatchFinishAction.SetScore("a", 2))
        state = matchFinishReducer(state, MatchFinishAction.SetGoals("a", "p1", 1))
        state = matchFinishReducer(state, MatchFinishAction.Submit("first"))
        val original = state.submittedTeams
        state = matchFinishReducer(state, MatchFinishAction.SubmitFailure("first", "OFFLINE"))
        assertEquals(1, state.goals("a", "p1"))
        val retry = MatchFinishAction.Retry()
        state = matchFinishReducer(state, retry)
        assertEquals(original, state.submittedTeams)
        val client = FakeAPIClient()
        matchFinishEffect(state, retry, client)
        assertEquals(original, client.finishedWith)
        state = matchFinishReducer(state, MatchFinishAction.SubmitFailure(retry.requestId, "FAILED"))
        state = matchFinishReducer(state, MatchFinishAction.SetGoals("a", "p1", 2))
        assertNull(state.error)
        assertFalse(matchFinishReducer(state, MatchFinishAction.Retry()).isSubmitting)
        assertEquals(2, matchFinishReducer(state, MatchFinishAction.Submit()).submittedTeams!!.first().playerGoals["p1"])
        val failure1 = MatchFinishAction.SubmitFailure("first", "FAILED")
        val failure2 = MatchFinishAction.SubmitFailure("first", "FAILED")
        assertNotEquals(failure1.eventId, failure2.eventId)
    }
}
