package com.iturrizaga.fairplay.features.matchcreation

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState
import com.iturrizaga.fairplay.core.app.mediators.matchesMediator
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchType
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.features.matchshare.*
import com.iturrizaga.fairplay.features.navigation.*
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.makeMatch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class MatchCreationFlowTest {
    @Test fun `NP-08 created feedback has a fresh event on every creation`() {
        val match = makeMatch()
        val first = com.iturrizaga.fairplay.features.matchshare.matchShareReducer(com.iturrizaga.fairplay.features.matchshare.MatchShareState(), com.iturrizaga.fairplay.features.matchshare.MatchShareAction.Load(match))
        val second = com.iturrizaga.fairplay.features.matchshare.matchShareReducer(first, com.iturrizaga.fairplay.features.matchshare.MatchShareAction.Load(match))
        assertNotNull(first.createdEvent)
        assertNotEquals(first.createdEvent, second.createdEvent)
        assertNull(com.iturrizaga.fairplay.features.matchshare.matchShareReducer(second, com.iturrizaga.fairplay.features.matchshare.MatchShareAction.DismissCreated).createdEvent)
    }

    private val valid = MatchCreationState(name = " Jueves ", date = 2000, location = " Cancha ")
    private class Client : APIClient by FakeAPIClient() {
        val requests = mutableListOf<CreationRequest>()
        var failure: Exception? = null
        override suspend fun createMatch(name: String, date: Long, location: String, matchType: MatchType, numTeams: Int): Match {
            requests += CreationRequest(name, date, location, matchType, numTeams)
            failure?.let { throw it }
            return makeMatch().copy(shareUrl = "https://convocados.pe/m/k3V9xQ2mPa")
        }
    }
    @Test fun `NP-12 NP-13 match dates use only the users matches and failure stays silent`() = runBlocking {
        val mine = makeMatch(id = "mine", date = 1000, registeredUserIds = listOf("u"))
        val other = makeMatch(id = "other", date = 2000)
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun fetchMatches(scope: String?): List<Match> {
                assertEquals("upcoming", scope)
                return listOf(mine, other)
            }
        }
        val request = MatchCreationAction.LoadMatchDates("u")
        val loading = matchCreationReducer(MatchCreationState(), request)
        val response = matchCreationEffect(loading, request, client).single() as MatchCreationAction.MatchDatesLoaded
        assertEquals(listOf(1000L), response.dates)
        assertEquals(listOf(1000L), matchCreationReducer(loading, response).matchDates)
        val failed = matchCreationEffect(loading, request, FakeAPIClient()).single() as MatchCreationAction.MatchDatesLoaded
        assertTrue(matchCreationReducer(loading, failed).matchDates.isEmpty())
    }

    @Test fun `10-1 10-2 buttons and totals follow form`() {
        assertFalse(MatchCreationState().canSubmit)
        assertTrue(valid.canSubmit)
        assertEquals(listOf(14,28,22,44), listOf(valid.maxPlayers, valid.copy(numTeams=4).maxPlayers, valid.copy(matchType=MatchType.FUTBOL_11).maxPlayers, valid.copy(matchType=MatchType.FUTBOL_11,numTeams=4).maxPlayers))
    }
    @Test fun `10-3 invalid fields do not submit`() = runBlocking {
        val state = matchCreationReducer(MatchCreationState(name=" ", location=" ", date=1), MatchCreationAction.Submit(2))
        assertTrue(state.nameError && state.locationError && state.dateError)
        assertTrue(matchCreationEffect(state, MatchCreationAction.Submit(2), Client()).isEmpty())
    }
    @Test fun `10-4 10-5 10-6 one request failure preserves form and retry repeats it`() = runBlocking {
        val client = Client().apply { failure = IOException() }
        val start = matchCreationEffect(valid, MatchCreationAction.Submit(1000), client).single() as MatchCreationAction.BeginSubmit
        val busy = matchCreationReducer(valid, start)
        assertFalse(busy.canSubmit)
        assertTrue(matchCreationEffect(busy, MatchCreationAction.Submit(1000), client).isEmpty())
        assertTrue(matchCreationEffect(busy, MatchCreationAction.BeginSubmit(start.request), client).isEmpty())
        val failed = matchCreationEffect(busy, start, client).single() as MatchCreationAction.SubmitFailure
        assertEquals(CreationError.OFFLINE, failed.error)
        assertEquals(com.iturrizaga.fairplay.R.string.matches_offline, matchCreationReducer(busy, failed).errorTitleRes)
        val saved = matchCreationReducer(busy, failed)
        assertEquals(valid.name, saved.name)
        val changed = matchCreationReducer(saved, MatchCreationAction.SetName("changed"))
        val retry = matchCreationEffect(changed, MatchCreationAction.Retry, client).single() as MatchCreationAction.BeginSubmit
        assertEquals(start.request, retry.request)
        client.failure = APIError.Conflict("forbidden", "NOT_AUTHORIZED")
        assertEquals(CreationError.FORBIDDEN, (matchCreationEffect(matchCreationReducer(changed, retry), retry, client).single() as MatchCreationAction.SubmitFailure).error)
        val forbidden = matchCreationReducer(matchCreationReducer(changed, retry), MatchCreationAction.SubmitFailure(CreationError.FORBIDDEN))
        assertFalse(forbidden.canRetry)
        assertEquals(2, client.requests.size)
        assertEquals(client.requests[0], client.requests[1])
    }
    @Test fun `10-4 10-6 success returns match and server errors retain request`() = runBlocking {
        val client = Client()
        val begin = matchCreationEffect(valid, MatchCreationAction.Submit(1000), client).single() as MatchCreationAction.BeginSubmit
        val busy = matchCreationReducer(valid, begin)
        val success = matchCreationEffect(busy, begin, client).single() as MatchCreationAction.SubmitSuccess
        assertEquals("https://convocados.pe/m/k3V9xQ2mPa", success.match.shareUrl)
        assertEquals(MatchCreationState(), matchCreationReducer(busy, success))
        client.failure = APIError.ServerError(500)
        val failure = matchCreationEffect(busy, begin, client).single() as MatchCreationAction.SubmitFailure
        assertEquals(CreationError.SERVER, failure.error)
        assertEquals(begin.request, matchCreationReducer(busy, failure).lastRequest)
    }
    @Test fun `11-1 default is next full hour at least an hour ahead`() {
        val now = 1730000000123L
        val date = defaultMatchDate(now)
        assertTrue(date >= now + 3600000)
        assertEquals(0L, date % 3600000)
    }
    @Test fun `12-1 success opens share then call and back closes share`() {
        val match = makeMatch().copy(shareUrl = "https://convocados.pe/m/k3V9xQ2mPa")
        val actions = matchesMediator(AppState(), AppAction.MatchCreation(MatchCreationAction.SubmitSuccess(match)))
        assertTrue(actions.any { it is AppAction.MatchShare && it.action is MatchShareAction.Load && it.action.match == match })
        assertTrue(actions.contains(AppAction.Navigation(NavigationAction.Push(AppRoute.MatchShare))))
        val state = AppState(matchShare = MatchShareState(match))
        assertTrue(matchesMediator(state, AppAction.MatchShare(MatchShareAction.ShowMatchCall)).contains(AppAction.Navigation(NavigationAction.Push(AppRoute.MatchRegistration))))
        assertTrue(matchesMediator(state, AppAction.MatchShare(MatchShareAction.Close)).contains(AppAction.Navigation(NavigationAction.Pop)))
    }
    @Test fun `12-2 each copy has a new event key and retains server url`() {
        val match = makeMatch().copy(shareUrl = "https://convocados.pe/m/k3V9xQ2mPa")
        val first = matchShareReducer(MatchShareState(match), MatchShareAction.CopyLink)
        val second = matchShareReducer(first, MatchShareAction.CopyLink)
        assertEquals(2L, second.copyEvent)
        assertEquals(match.shareUrl, second.match?.shareUrl)
    }
}
