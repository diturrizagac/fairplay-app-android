package com.iturrizaga.fairplay.features.deeplink

import com.iturrizaga.fairplay.core.app.*
import com.iturrizaga.fairplay.core.app.mediators.sessionMediator
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.core.network.matchlink.MatchLinkAPI
import com.iturrizaga.fairplay.features.auth.*
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.support.makeMatch
import com.iturrizaga.fairplay.support.makeUser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class DeepLinkTest {
    @Test fun parserAcceptsOnlyValidLinks() {
        assertEquals("Ab123456", slugFromUrl("https://convocados.pe/m/Ab123456"))
        assertEquals("Ab123456", slugFromUrl("convocados://m/Ab123456"))
        listOf("https://convocados.pe/m/short", "convocados://m/abc%2Fdefgh", "https://convocados.pe/m/abcdefgh/extra", "http://convocados.pe/m/abcdefgh", "https://convocados.pe/m/abcdefgh?x=1").forEach { assertNull(slugFromUrl(it)) }
    }
    @Test fun authenticatedLinkOnlyFetchesThenNavigates() = runBlocking {
        val start = AppState(auth = AuthState(session = AppSession.AUTHENTICATED, currentUser = makeUser()))
        val open = AppAction.DeepLink(DeepLinkAction.Open("convocados://m/abcdefgh"))
        val pending = appReducer(start, open)
        assertEquals(listOf(AppAction.DeepLink(DeepLinkAction.Fetch("abcdefgh"))), sessionMediator(pending, open))
        val found = AppAction.DeepLink(DeepLinkAction.Found("abcdefgh", makeMatch("m1")))
        val results = sessionMediator(appReducer(pending, found), found)
        assertEquals(3, results.size)
        assertTrue(results[0] is AppAction.DeepLink)
        assertTrue((results[1] as AppAction.MatchRegistration).action is MatchRegistrationAction.Show)
        assertTrue((results[2] as AppAction.Navigation).action is NavigationAction.Push)
    }
    @Test fun loggedOutLinkWaitsForLogin() {
        val open = AppAction.DeepLink(DeepLinkAction.Open("convocados://m/abcdefgh"))
        val pending = appReducer(AppState(), open)
        assertTrue(sessionMediator(pending, open).isEmpty())
        assertEquals("abcdefgh", pending.deepLink.pendingSlug)
    }

    @Test fun expiredSessionKeepsTheLinkAndLogoutDropsIt() {
        val start = AppState(
            auth = AuthState(session = AppSession.AUTHENTICATED, currentUser = makeUser()),
            deepLink = DeepLinkState(pendingSlug = "abcdefgh")
        )
        fun after(action: AuthAction) =
            sessionMediator(start, AppAction.Auth(action)).fold(start, ::appReducer).deepLink.pendingSlug
        assertEquals("abcdefgh", after(AuthAction.SessionExpired))
        assertNull(after(AuthAction.Logout))
    }

    @Test fun linkWaitsForOnboardingBeforeFetching() {
        val user = makeUser(playerId = null)
        val login = AppAction.Auth(AuthAction.LoginSuccess(user, "token"))
        val state = AppState(deepLink = DeepLinkState(pendingSlug = "abcdefgh"))
        val afterLogin = appReducer(state, login)
        val actions = sessionMediator(afterLogin, login)
        assertTrue(actions.none { it is AppAction.DeepLink })
        val ready = AppAction.Auth(AuthAction.LoginSuccess(user.copy(playerId = "p1"), "token"))
        assertTrue(sessionMediator(appReducer(afterLogin, ready), ready).contains(AppAction.DeepLink(DeepLinkAction.Fetch("abcdefgh"))))
    }

    @Test fun unauthorizedFetchDoesNotDiscardTheLink() = runBlocking {
        val api = object : MatchLinkAPI {
            override suspend fun fetchMatchBySlug(slug: String): Match = throw APIError.Unauthorized()
        }
        val state = DeepLinkState(pendingSlug = "abcdefgh")
        assertTrue(deepLinkEffect(state, DeepLinkAction.Fetch("abcdefgh"), api).isEmpty())
    }
}
