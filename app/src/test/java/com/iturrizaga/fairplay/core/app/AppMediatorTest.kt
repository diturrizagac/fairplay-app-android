package com.iturrizaga.fairplay.core.app

import com.iturrizaga.fairplay.features.auth.AppSession
import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matches.MatchListState
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishAction
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishState
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationState
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementAction
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementState
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.features.editprofile.EditProfileAction
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.onboarding.OnboardingAction
import com.iturrizaga.fairplay.features.players.PlayerDetailState
import com.iturrizaga.fairplay.features.players.PlayerListAction
import com.iturrizaga.fairplay.features.players.PlayerListState
import com.iturrizaga.fairplay.features.profile.ProfileAction
import com.iturrizaga.fairplay.features.profile.ProfileState
import com.iturrizaga.fairplay.support.makeMatch
import com.iturrizaga.fairplay.support.makePlayer
import com.iturrizaga.fairplay.support.makeTeam
import com.iturrizaga.fairplay.support.makeUser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Applies the action and every follow-up the mediator emits, like the Store does. */
private suspend fun dispatch(action: AppAction, state: AppState): AppState {
    var next = appReducer(state, action)
    for (followUp in makeMediator()(next, action)) {
        next = dispatch(followUp, next)
    }
    return next
}

class AppMediatorTest {
    @Test fun `SU-08 the created account message reaches onboarding only after a sign-up`() = runBlocking<Unit> {
        val user = makeUser(playerId = null)
        assertTrue(dispatch(AppAction.Auth(AuthAction.LoginSuccess(user, "t", accountCreated = true)), AppState()).onboarding.accountCreatedEvent != null)
        assertNull(dispatch(AppAction.Auth(AuthAction.LoginSuccess(user, "t")), AppState()).onboarding.accountCreatedEvent)
    }

    @Test fun openingSignup_clearsTheLoginError() = runBlocking<Unit> {
        val state = AppState(auth = com.iturrizaga.fairplay.features.auth.AuthState(error = com.iturrizaga.fairplay.features.auth.AuthError.SERVER))
        val next = dispatch(AppAction.Navigation(NavigationAction.Push(AppRoute.Signup)), state)
        assertEquals(null, next.auth.error)
    }

    @Test fun loginWithProfile_clearsNavigation() = runBlocking<Unit> {
        val start = AppState(navigation = appReducer(AppState(), AppAction.Navigation(NavigationAction.Push(AppRoute.Signup))).navigation)
        val state = dispatch(AppAction.Auth(AuthAction.LoginSuccess(makeUser(), "t")), start)
        assertEquals(AppSession.AUTHENTICATED, state.auth.session)
        assertTrue(state.navigation.stack.isEmpty())
    }

    @Test fun loginWithoutProfile_startsOnboarding() = runBlocking<Unit> {
        val user = makeUser(playerId = null)
        val state = dispatch(AppAction.Auth(AuthAction.LoginSuccess(user, "t")), AppState())
        assertEquals(listOf<AppRoute>(AppRoute.Onboarding), state.navigation.stack)
        assertEquals(user, state.onboarding.pendingUser)
        assertEquals("t", state.onboarding.pendingToken)
    }

    @Test fun loginSuccess_mirrorsUserIntoMatchList() = runBlocking<Unit> {
        val state = dispatch(AppAction.Auth(AuthAction.LoginSuccess(makeUser(id = "u9", isAdmin = true), "t")), AppState())
        assertEquals("u9", state.matchList.currentUserId)
        assertTrue(state.matchList.isAdmin)
    }

    private suspend fun submittingProfile(): AppState {
        val login = AppAction.Auth(AuthAction.LoginSuccess(makeUser(playerId = null), "t"))
        return listOf(
            OnboardingAction.SetPosition(PlayerPosition.FORWARD),
            OnboardingAction.SetBirthDate(1L),
            OnboardingAction.Submit
        ).fold(dispatch(login, AppState())) { state, action -> dispatch(AppAction.Onboarding(action), state) }
    }

    @Test fun lateOnboardingSuccess_doesNotGiveItsPlayerToTheNewSession() = runBlocking<Unit> {
        val old = submittingProfile().onboarding.requestId!!
        val current = submittingProfile()
        val state = dispatch(AppAction.Onboarding(OnboardingAction.SubmitSuccess("old-player", old)), current)
        assertEquals(current, state)
        assertNull(state.auth.currentUser?.playerId)
    }

    @Test fun onboardingSuccess_completesLoginWithPlayerId() = runBlocking<Unit> {
        var state = submittingProfile()
        val answer = OnboardingAction.SubmitSuccess("new-player", state.onboarding.requestId!!)
        state = dispatch(AppAction.Onboarding(answer), state)
        assertEquals("new-player", state.auth.currentUser?.playerId)
        assertTrue(state.navigation.stack.isEmpty())
    }

    @Test fun registrationConfirmed_13_3_updatesListAndStays() = runBlocking<Unit> {
        val match = makeMatch("m1")
        var state = dispatch(AppAction.MatchList(MatchListAction.ShowRegistration(match)), AppState(matchList = MatchListState(matches = listOf(match))))
        assertEquals(listOf<AppRoute>(AppRoute.MatchRegistration), state.navigation.stack)
        val joined = makeMatch("m1", registeredUserIds = listOf("u1"))
        state = dispatch(AppAction.MatchRegistration(MatchRegistrationAction.ConfirmSuccess(joined)), state)
        assertEquals(listOf(joined), state.matchList.matches)
        assertEquals(setOf("m1"), state.matchList.registeredMatchIds)
        assertEquals(listOf<AppRoute>(AppRoute.MatchRegistration), state.navigation.stack)
    }

    @Test fun balanceSuccess_updatesListAndStaysOnScreen() = runBlocking<Unit> {
        val match = makeMatch("m1")
        var state = dispatch(AppAction.MatchList(MatchListAction.ShowArrangement(match)), AppState(matchList = MatchListState(matches = listOf(match))))
        val ready = makeMatch("m1", status = MatchStatus.READY, teams = listOf(makeTeam("a", listOf("p1"))))
        val request = TeamArrangementAction.Balance()
        state = state.copy(teamArrangement = state.teamArrangement.copy(isBalancing = true, balanceRequest = request))
        state = dispatch(AppAction.TeamArrangement(TeamArrangementAction.BalanceSuccess(request, ready)), state)
        assertEquals(listOf(ready), state.matchList.matches)
        assertEquals(ready, state.teamArrangement.match)
        assertEquals(listOf<AppRoute>(AppRoute.TeamArrangement), state.navigation.stack)
        state = dispatch(AppAction.TeamArrangement(TeamArrangementAction.Close), state)
        assertTrue(state.navigation.stack.isEmpty())
    }

    private val readyToFinish = makeMatch("m1", status = MatchStatus.READY, teams = listOf(makeTeam("a", listOf("p1"))))

    private suspend fun savingFrom(open: AppAction, state: AppState): AppState =
        dispatch(AppAction.MatchFinish(MatchFinishAction.Submit("save")), dispatch(open, state))

    private suspend fun matchCallOpen(): AppState {
        val state = dispatch(AppAction.MatchList(MatchListAction.ShowRegistration(readyToFinish)), AppState())
        return dispatch(AppAction.MatchRegistration(MatchRegistrationAction.LoadSuccess(state.matchRegistration.loadRequestId!!, readyToFinish)), state)
    }

    @Test fun `24-2 finishing from the list opens the finished match call`() = runBlocking<Unit> {
        var state = savingFrom(AppAction.MatchList(MatchListAction.ShowFinish(readyToFinish)), AppState(matchList = MatchListState(matches = listOf(readyToFinish))))
        val finished = readyToFinish.copy(status = MatchStatus.FINISHED)
        state = dispatch(AppAction.MatchFinish(MatchFinishAction.SubmitSuccess("save", finished)), state)
        assertEquals(listOf(finished), state.matchList.matches)
        assertTrue(state.playerList.isLoading)
        assertEquals(listOf<AppRoute>(AppRoute.MatchRegistration), state.navigation.stack)
        assertEquals(finished, state.matchRegistration.match)
        assertTrue(state.matchRegistration.hasLoaded)
    }

    @Test fun `24-2 finish returns updated match call`() = runBlocking<Unit> {
        var state = savingFrom(AppAction.MatchRegistration(MatchRegistrationAction.ShowFinish(readyToFinish)), matchCallOpen())
        val finished = readyToFinish.copy(status = MatchStatus.FINISHED)
        state = dispatch(AppAction.MatchFinish(MatchFinishAction.SubmitSuccess("save", finished)), state)
        assertEquals(listOf<AppRoute>(AppRoute.MatchRegistration), state.navigation.stack)
        assertEquals(finished, state.matchRegistration.match)
        assertFalse(state.matchRegistration.isLoading)
    }

    @Test fun `24-4 conflict returns to match call, reloads it and keeps the announcement`() = runBlocking<Unit> {
        var state = savingFrom(AppAction.MatchRegistration(MatchRegistrationAction.ShowFinish(readyToFinish)), matchCallOpen())
        assertNull(state.matchRegistration.loadRequestId)
        state = dispatch(AppAction.MatchFinish(MatchFinishAction.SubmitFailure("save", "CONFLICT")), state)
        assertEquals(listOf<AppRoute>(AppRoute.MatchRegistration), state.navigation.stack)
        org.junit.Assert.assertNotNull(state.matchRegistration.finishClosedEventId)
        org.junit.Assert.assertNotNull(state.matchRegistration.loadRequestId)
        assertNull(state.matchFinish.match)
    }

    @Test fun `24-4 conflict from the list opens the match call with the announcement`() = runBlocking<Unit> {
        var state = savingFrom(AppAction.MatchList(MatchListAction.ShowFinish(readyToFinish)), AppState())
        state = dispatch(AppAction.MatchFinish(MatchFinishAction.SubmitFailure("save", "CONFLICT")), state)
        assertEquals(listOf<AppRoute>(AppRoute.MatchRegistration), state.navigation.stack)
        assertEquals("m1", state.matchRegistration.match?.id)
        org.junit.Assert.assertNotNull(state.matchRegistration.finishClosedEventId)
        org.junit.Assert.assertNotNull(state.matchRegistration.loadRequestId)
    }

    @Test fun `24-2 an answer after a deep link leaves the opened match on screen`() = runBlocking<Unit> {
        val other = makeMatch("m2")
        for (answer in listOf(MatchFinishAction.SubmitSuccess("save", readyToFinish.copy(status = MatchStatus.FINISHED)), MatchFinishAction.SubmitFailure("save", "CONFLICT"))) {
            var state = savingFrom(AppAction.MatchRegistration(MatchRegistrationAction.ShowFinish(readyToFinish)), matchCallOpen())
            state = dispatch(AppAction.MatchList(MatchListAction.ShowRegistration(other)), state)
            state = dispatch(AppAction.MatchFinish(answer), state)
            assertEquals(listOf<AppRoute>(AppRoute.MatchRegistration, AppRoute.MatchRegistration), state.navigation.stack)
            assertEquals(other, state.matchRegistration.match)
            assertNull(state.matchRegistration.finishClosedEventId)
        }
    }

    @Test fun `24-2 an old answer does not close a newer form`() = runBlocking<Unit> {
        var state = savingFrom(AppAction.MatchList(MatchListAction.ShowFinish(readyToFinish)), AppState())
        for (answer in listOf(MatchFinishAction.SubmitSuccess("old", readyToFinish), MatchFinishAction.SubmitFailure("old", "CONFLICT"))) {
            state = dispatch(AppAction.MatchFinish(answer), state)
            assertEquals(AppRoute.MatchFinish, state.navigation.stack.last())
            assertTrue(state.matchFinish.isSubmitting)
        }
    }

    @Test fun `29-3 logout resets every feature`() = runBlocking<Unit> {
        val state = dispatch(AppAction.Auth(AuthAction.Logout), loggedInStateWithData())
        assertInitialFeatureState(state)
        assertEquals(AppSession.UNAUTHENTICATED, state.auth.session)
        assertFalse(state.auth.isSessionExpired)
    }

    @Test fun `32-2 account deletion resets every feature and returns to auth`() = runBlocking<Unit> {
        val request = ProfileAction.BeginDelete("secret")
        val initial = loggedInStateWithData()
        val state = dispatch(AppAction.Profile(ProfileAction.DeleteAccountSucceeded(request)), initial.copy(profile = initial.profile.copy(pendingDelete = request)))
        assertInitialFeatureState(state)
        assertEquals(AppSession.UNAUTHENTICATED, state.auth.session)
        assertNull(state.auth.token)
        assertFalse(state.auth.isSessionExpired)
    }

    @Test fun `29-2 a saved profile closes only its form and updates the list`() = runBlocking<Unit> {
        val player = makePlayer().copy(birthDate = 946684800000L)
        var state = loggedInStateWithData().copy(navigation = com.iturrizaga.fairplay.features.navigation.NavigationState())
        state = dispatch(AppAction.EditProfile(EditProfileAction.Open(player)), state)
        val request = EditProfileAction.BeginSave(PlayerPosition.GOALKEEPER, null, 946684800000L)
        state = dispatch(AppAction.EditProfile(request), state)
        assertEquals(request, dispatch(AppAction.EditProfile(EditProfileAction.Open(player)), state).editProfile.pending)
        state = dispatch(AppAction.Navigation(NavigationAction.Push(AppRoute.MatchRegistration)), state)
        val saved = player.copy(position = PlayerPosition.GOALKEEPER, secondaryPosition = null)
        state = dispatch(AppAction.EditProfile(EditProfileAction.Saved(request, saved)), state)
        assertEquals(listOf(AppRoute.MatchRegistration), state.navigation.stack)
        assertEquals(saved, state.playerList.players.first { it.id == saved.id })
        assertTrue(state.profile.savedEvent > state.profile.shownSavedEvent)
        assertNull(state.editProfile.original)
    }

    @Test fun `33-1 a save that ends after logout changes nothing`() = runBlocking<Unit> {
        val player = makePlayer().copy(birthDate = 946684800000L)
        var state = dispatch(AppAction.EditProfile(EditProfileAction.Open(player)), loggedInStateWithData())
        val request = EditProfileAction.BeginSave(PlayerPosition.GOALKEEPER, null, 946684800000L)
        state = dispatch(AppAction.EditProfile(request), state)
        val signedOut = dispatch(AppAction.Auth(AuthAction.Logout), state)
        assertNull(signedOut.editProfile.pending)
        assertEquals(signedOut, dispatch(AppAction.EditProfile(EditProfileAction.Saved(request, player)), signedOut))
    }

    @Test fun sessionExpired_resetsEveryFeatureAndFlagsMessage() = runBlocking<Unit> {
        val state = dispatch(AppAction.Auth(AuthAction.SessionExpired), loggedInStateWithData())
        assertInitialFeatureState(state)
        assertEquals(AppSession.UNAUTHENTICATED, state.auth.session)
        assertTrue(state.auth.isSessionExpired)
    }

    private suspend fun loggedInStateWithData(): AppState {
        var state = dispatch(AppAction.Auth(AuthAction.LoginSuccess(makeUser(), "t")), AppState())
        state = dispatch(AppAction.MatchList(MatchListAction.FetchSuccess(listOf(makeMatch()))), state)
        state = dispatch(AppAction.MatchList(MatchListAction.MarkRegistered("m1")), state)
        val fetch = PlayerListAction.BeginFetch()
        state = dispatch(AppAction.PlayerList(PlayerListAction.FetchSuccess(fetch, listOf(makePlayer()))), state.copy(playerList = state.playerList.copy(pending = fetch)))
        state = dispatch(AppAction.PlayerList(PlayerListAction.ShowDetail(makePlayer())), state)
        state = dispatch(AppAction.Profile(ProfileAction.ShowDeleteAccount), state)
        state = dispatch(AppAction.MatchList(MatchListAction.ShowRegistration(makeMatch())), state)
        state = dispatch(AppAction.MatchCreation(MatchCreationAction.SetName("Jueves")), state)
        state = dispatch(AppAction.Onboarding(OnboardingAction.Setup(makeUser(playerId = null), "t")), state)
        state = dispatch(AppAction.MatchList(MatchListAction.ShowFinish(makeMatch(teams = listOf(makeTeam("a", listOf("p1")))))), state)
        state = dispatch(AppAction.TeamArrangement(TeamArrangementAction.Load(makeMatch())), state)
        assertTrue(state.navigation.stack.isNotEmpty())
        assertEquals(setOf("m1"), state.matchList.registeredMatchIds)
        return state
    }

    private fun assertInitialFeatureState(state: AppState) {
        assertTrue(state.navigation.stack.isEmpty())
        assertEquals(PlayerListState(), state.playerList)
        assertEquals(PlayerDetailState(), state.playerDetail)
        assertEquals(ProfileState(), state.profile)
        assertEquals(MatchListState(), state.matchList)
        assertEquals(MatchRegistrationState(), state.matchRegistration)
        assertEquals(TeamArrangementState(), state.teamArrangement)
        assertEquals(MatchFinishState(), state.matchFinish)
        // Onboarding and creation defaults include "now"-based dates, so compare the rest.
        assertNull(state.onboarding.pendingUser)
        assertNull(state.onboarding.pendingToken)
        assertEquals("", state.matchCreation.name)
    }

    @Test fun `18-1 AC-9 teams route uses viewer role and confirmation returns to match`() = runBlocking<Unit> {
        val match = makeMatch("m1", status = MatchStatus.READY, teams = listOf(makeTeam("a", listOf("p1"))))
        val auth = com.iturrizaga.fairplay.features.auth.AuthState(currentUser = makeUser(isAdmin = false))
        val initial = AppState(auth = auth, matchRegistration = com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationState(match = match))
        val opened = dispatch(AppAction.MatchList(MatchListAction.ShowArrangement(match)), initial)
        assertFalse(opened.teamArrangement.isOrganizer)
        assertEquals(AppRoute.TeamArrangement, opened.navigation.stack.last())
        val closed = dispatch(AppAction.TeamArrangement(TeamArrangementAction.Close), opened)
        assertEquals(match, closed.matchRegistration.match)
        assertTrue(closed.navigation.stack.isEmpty())
    }

    @Test fun `18-1 build updates open match detail without another request`() = runBlocking<Unit> {
        val original = makeMatch("m1")
        val ready = original.copy(status = MatchStatus.READY, teams = listOf(makeTeam("a", listOf("p1"))))
        val initial = AppState(matchRegistration = com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationState(match = original))
        val updated = dispatch(AppAction.TeamArrangement(TeamArrangementAction.BalanceSuccess(TeamArrangementAction.Balance(), ready)), initial)
        assertEquals(ready, updated.matchRegistration.match)
    }
}
