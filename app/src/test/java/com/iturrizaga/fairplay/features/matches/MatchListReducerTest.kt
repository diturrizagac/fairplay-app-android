package com.iturrizaga.fairplay.features.matches

import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.makeMatch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchListReducerTest {
    @Test fun `07-2 08-2 only one request per scope`() = runBlocking {
        val request = MatchListAction.BeginFetch(MatchListFilter.UPCOMING)
        val state = matchListReducer(MatchListState(), request)
        assertTrue(state.loadingCurrent)
        assertTrue(matchListEffect(state, MatchListAction.Refresh, FakeAPIClient()).isEmpty())
        val duplicate = MatchListAction.BeginFetch(MatchListFilter.UPCOMING)
        assertTrue(matchListEffect(matchListReducer(state, duplicate), duplicate, FakeAPIClient()).isEmpty())
    }

    @Test fun `07-3 07-4 08-4 08-5 retry retains cached scope`() = runBlocking {
        val match = makeMatch("cached")
        var state = matchListReducer(MatchListState(), MatchListAction.FetchSuccess(listOf(match)))
        state = matchListReducer(state, MatchListAction.FetchFailure("offline"))
        assertEquals(listOf(match), state.visibleMatches)
        assertEquals("offline", state.currentError)
        assertEquals(listOf(MatchListAction.BeginFetch(MatchListFilter.UPCOMING)), matchListEffect(state, MatchListAction.Refresh, FakeAPIClient()))
        state = matchListReducer(state, MatchListAction.SetFilter(MatchListFilter.HISTORY))
        assertEquals(listOf(MatchListAction.BeginFetch(MatchListFilter.HISTORY)), matchListEffect(state, MatchListAction.SetFilter(MatchListFilter.HISTORY), FakeAPIClient()))
        state = matchListReducer(state, MatchListAction.FetchFailure("offline", MatchListFilter.HISTORY))
        assertEquals("offline", state.currentError)
        assertEquals(listOf(MatchListAction.BeginFetch(MatchListFilter.HISTORY)), matchListEffect(state, MatchListAction.Refresh, FakeAPIClient()))
    }

    @Test fun `07-3 08-5 retries send the selected scope`() = runBlocking {
        val scopes = mutableListOf<String?>()
        val client = object : com.iturrizaga.fairplay.core.network.APIClient by FakeAPIClient() {
            override suspend fun fetchMatches(scope: String?): List<com.iturrizaga.fairplay.core.models.Match> {
                scopes += scope
                throw IllegalStateException("offline")
            }
        }
        for (filter in MatchListFilter.entries) {
            val request = MatchListAction.BeginFetch(filter)
            val state = matchListReducer(MatchListState(filter = filter), request)
            val failure = matchListEffect(state, request, client).single() as MatchListAction.FetchFailure
            val failed = matchListReducer(state, failure)
            val retry = matchListEffect(failed, MatchListAction.Refresh, client).single() as MatchListAction.BeginFetch
            matchListEffect(matchListReducer(failed, retry), retry, client)
        }
        assertEquals(listOf("upcoming", "upcoming", "history", "history"), scopes)
    }

    @Test fun `07-1 08-1 08-3 09-1 presenter and independent caches`() {
        val full = makeMatch("full", date = 1).copy(spotsLeft = 0)
        val open = makeMatch("open", date = 2).copy(spotsLeft = 2, viewer = com.iturrizaga.fairplay.core.models.MatchViewer(isRegistered = true))
        val past = makeMatch("past", status = MatchStatus.FINISHED).copy(viewer = com.iturrizaga.fairplay.core.models.MatchViewer(result = com.iturrizaga.fairplay.core.models.TeamResult.WIN))
        var state = matchListReducer(MatchListState(isAdmin = true), MatchListAction.FetchSuccess(listOf(full, open)))
        assertEquals(open, state.highlighted)
        assertEquals(full, state.copy(matches = listOf(full)).highlighted)
        assertEquals(com.iturrizaga.fairplay.R.string.matches_complete, MatchListPresenter.highlightSpotsLabel(full))
        assertFalse(MatchListPresenter.showFab(state.copy(isAdmin = false)))
        assertEquals(com.iturrizaga.fairplay.R.string.matches_already_registered, MatchListPresenter.registrationLabel(open))
        assertEquals(com.iturrizaga.fairplay.R.string.matches_full, MatchListPresenter.availabilityLabel(full))
        state = matchListReducer(state, MatchListAction.FetchSuccess(listOf(past), MatchListFilter.HISTORY))
        assertEquals(open, state.highlighted)
        assertEquals(com.iturrizaga.fairplay.R.string.matches_win, MatchListPresenter.resultLabel(past))
        assertEquals(null, MatchListPresenter.resultLabel(open))
        assertTrue(MatchListPresenter.showFab(state.copy(filter = MatchListFilter.HISTORY)))
        state = matchListReducer(state, MatchListAction.FetchSuccess(emptyList()))
        assertFalse(MatchListPresenter.showFab(state))
        assertEquals(listOf(past), state.copy(filter = MatchListFilter.HISTORY).visibleMatches)
    }

    @Test fun fetchSuccess_derivesRegistrationFromRoster() {
        val matches = listOf(
            makeMatch(id = "joined", registeredUserIds = listOf("me", "other")),
            makeMatch(id = "open", registeredUserIds = listOf("other"))
        )
        val state = matchListReducer(MatchListState(currentUserId = "me"), MatchListAction.FetchSuccess(matches))
        assertFalse(state.isLoading)
        assertEquals(setOf("joined"), state.registeredMatchIds)
    }

    @Test fun updateMatch_replacesById_andResyncsRegistration() {
        val start = MatchListState(matches = listOf(makeMatch("1")), registeredMatchIds = setOf("1"), currentUserId = "me")
        val updated = makeMatch("1", status = MatchStatus.READY, registeredUserIds = listOf("other"))
        val state = matchListReducer(start, MatchListAction.UpdateMatch(updated))
        assertEquals(listOf(updated), state.matches)
        assertTrue(state.registeredMatchIds.isEmpty())
    }

    @Test fun updateMatch_appendsUnknownMatch() {
        val state = matchListReducer(MatchListState(matches = listOf(makeMatch("1"))), MatchListAction.UpdateMatch(makeMatch("2")))
        assertEquals(listOf("1", "2"), state.matches.map { it.id })
    }

    @Test fun setCurrentUser_recomputesRegistrationForNewUser() {
        val start = MatchListState(
            matches = listOf(makeMatch("a", registeredUserIds = listOf("alice")), makeMatch("b", registeredUserIds = listOf("bob"))),
            registeredMatchIds = setOf("a"),
            currentUserId = "alice"
        )
        val state = matchListReducer(start, MatchListAction.SetCurrentUser("bob", isAdmin = true))
        assertEquals("bob", state.currentUserId)
        assertTrue(state.isAdmin)
        assertEquals(setOf("b"), state.registeredMatchIds)
    }

    @Test fun unregisterFailure_restoresRegistrationAndShowsError() {
        var state = matchListReducer(MatchListState(registeredMatchIds = setOf("1")), MatchListAction.Unregister("1"))
        assertTrue(state.registeredMatchIds.isEmpty())
        state = matchListReducer(state, MatchListAction.UnregisterFailure("1", "nope"))
        assertEquals(setOf("1"), state.registeredMatchIds)
        assertEquals("nope", state.error)
    }

    @Test fun visibleMatches_filtersAndSorts() {
        val early = makeMatch("early", date = 100)
        val late = makeMatch("late", status = MatchStatus.READY, date = 200)
        val oldFinish = makeMatch("old", status = MatchStatus.FINISHED, date = 300, finishedAt = 300)
        val newFinish = makeMatch("new", status = MatchStatus.FINISHED, date = 400, finishedAt = 400)
        val state = MatchListState(matches = listOf(late, newFinish, early, oldFinish))
        assertEquals(listOf("early", "late"), state.visibleMatches.map { it.id })
        assertEquals(listOf("new", "old"), state.copy(filter = MatchListFilter.HISTORY).visibleMatches.map { it.id })
    }

    @Test fun unregisterEffect_refreshesTheMatch() = runBlocking<Unit> {
        val fresh = makeMatch("1", registeredUserIds = emptyList())
        val client = FakeAPIClient().apply { getMatchResult = Result.success(fresh) }
        val actions = matchListEffect(MatchListState(), MatchListAction.Unregister("1"), client)
        assertEquals("1", client.unregisteredMatchId)
        assertEquals(listOf(MatchListAction.UpdateMatch(fresh)), actions)
    }
}
