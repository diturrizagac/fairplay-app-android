package com.iturrizaga.fairplay.features.matchregistration

import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.support.makeMatch
import org.junit.Assert.*
import org.junit.Test

class MatchCallPresenterTest {
    @Test fun `MC-11 cancelled match has no actions`() {
        val ui = presentMatchCall(makeMatch(status = MatchStatus.CANCELLED), true, true)
        assertTrue(ui.cancelled)
        assertEquals(MatchCallButton.NONE, ui.button)
        assertFalse(ui.showUnregister)
        assertFalse(ui.showOrganizer)
        assertFalse(ui.showFinish)
    }

    @Test fun `13-1 organizer can arrange when minimum is met`() {
        val match = makeMatch().copy(registeredCount = 8, minPlayersToArrange = 8)
        val ui = presentMatchCall(match, false, true)
        assertEquals(MatchCallStatus.OPEN, ui.status)
        assertEquals(MatchCallButton.JOIN, ui.button)
        assertTrue(ui.showOrganizer)
        assertTrue(ui.canArrange)
        assertFalse(ui.showFinish)
    }

    @Test fun `17-2 organizer can open build screen below minimum`() {
        val match = makeMatch().copy(registeredCount = 1, minPlayersToArrange = 14)
        assertTrue(presentMatchCall(match, false, true).canArrange)
    }

    @Test fun `18-1 AC-9 ready teams can be opened by player`() {
        val match = makeMatch(status = MatchStatus.READY)
        assertTrue(presentMatchCall(match, true, false).showTeams)
        assertFalse(presentMatchCall(match, true, true).showTeams)
        assertFalse(presentMatchCall(makeMatch(), true, false).showTeams)
    }

    @Test fun `13-2 player can join and has no organizer actions`() {
        val ui = presentMatchCall(makeMatch(), false, false)
        assertEquals(MatchCallButton.JOIN, ui.button)
        assertFalse(ui.showOrganizer)
        assertFalse(ui.showUnregister)
    }

    @Test fun `13-3 registered player can leave`() {
        val ui = presentMatchCall(makeMatch(), true, false)
        assertEquals(MatchCallButton.REGISTERED, ui.button)
        assertTrue(ui.showUnregister)
    }

    @Test fun `15-1 full match offers waitlist`() {
        val ui = presentMatchCall(makeMatch().copy(spotsLeft = 0), false, false)
        assertEquals(MatchCallStatus.FULL, ui.status)
        assertEquals(MatchCallButton.WAITLIST_JOIN, ui.button)
        assertTrue(ui.showWaitlist)
    }

    @Test fun `15-3 waitlisted player can leave and promoted player is registered`() {
        val full = makeMatch().copy(spotsLeft = 0, viewer = com.iturrizaga.fairplay.core.models.MatchViewer(waitlistPosition = 2))
        assertEquals(MatchCallButton.WAITLIST_LEAVE, presentMatchCall(full, false, false).button)
        assertEquals(MatchCallButton.WAITLIST_LEAVE, presentMatchCall(full, false, true).button)
        assertEquals(MatchCallButton.REGISTERED, presentMatchCall(full.copy(viewer = com.iturrizaga.fairplay.core.models.MatchViewer(isRegistered = true)), true, false).button)
        for (status in listOf(MatchStatus.READY, MatchStatus.FINISHED, MatchStatus.CANCELLED)) {
            val ui = presentMatchCall(full.copy(status = status), false, false)
            assertEquals(MatchCallButton.NONE, ui.button)
            assertFalse(ui.showWaitlist)
        }
    }

    @Test fun `13-1 ready match finish is only shown to organizer`() {
        val match = makeMatch(status = MatchStatus.READY)
        val organizer = presentMatchCall(match, false, true)
        assertTrue(organizer.showFinish)
        assertEquals(MatchCallButton.NONE, organizer.button)
        assertFalse(presentMatchCall(match, false, false).showFinish)
        assertFalse(presentMatchCall(makeMatch(status = MatchStatus.FINISHED), false, true).showFinish)
    }

    @Test fun `14-2 a second request is rejected while signing up`() {
        val first = MatchRegistrationAction.Confirm("first")
        val second = MatchRegistrationAction.Confirm("second")
        val busy = matchRegistrationReducer(MatchRegistrationState(match = makeMatch()), first)
        assertEquals(busy, matchRegistrationReducer(busy, second))
        assertEquals("first", busy.requestId)
    }

    @Test fun `14-3 failure keeps the match and retry can start`() {
        val match = makeMatch()
        val busy = matchRegistrationReducer(MatchRegistrationState(match = match), MatchRegistrationAction.Confirm("first"))
        val failed = matchRegistrationReducer(busy, MatchRegistrationAction.ConfirmFailure("error"))
        assertEquals(match, failed.match)
        assertEquals("error", failed.error)
        val retry = matchRegistrationReducer(failed, MatchRegistrationAction.Confirm("retry"))
        assertEquals("retry", retry.requestId)
        assertNull(retry.error)
    }
    @Test fun `13-4 opening loads detail and ignores an overlapping retry`() {
        val match = makeMatch()
        val loading = matchRegistrationReducer(MatchRegistrationState(), MatchRegistrationAction.Show(match, "first"))
        assertTrue(loading.isLoading)
        assertFalse(loading.hasLoaded)
        assertEquals(loading, matchRegistrationReducer(loading, MatchRegistrationAction.Reload("second")))
        assertEquals(loading, matchRegistrationReducer(loading, MatchRegistrationAction.LoadSuccess("old", match)))
    }

    @Test fun `13-5 refresh failure retains last detail and retry uses the same match`() {
        val match = makeMatch()
        val loading = matchRegistrationReducer(MatchRegistrationState(), MatchRegistrationAction.Show(match, "first"))
        val loaded = matchRegistrationReducer(loading, MatchRegistrationAction.LoadSuccess("first", match))
        val refreshing = matchRegistrationReducer(loaded, MatchRegistrationAction.Reload("second"))
        val failed = matchRegistrationReducer(refreshing, MatchRegistrationAction.LoadFailure("second", false))
        assertTrue(failed.hasLoaded)
        assertTrue(failed.loadFailed)
        assertEquals(match, failed.match)
        val retry = matchRegistrationReducer(failed, MatchRegistrationAction.Reload("third"))
        assertEquals(match.id, retry.match?.id)
        assertTrue(retry.isLoading)
    }

    @Test fun `13-6 initial failure permits retry and distinguishes not found`() {
        val loading = matchRegistrationReducer(MatchRegistrationState(), MatchRegistrationAction.Show(makeMatch(), "first"))
        val failed = matchRegistrationReducer(loading, MatchRegistrationAction.LoadFailure("first", false))
        assertFalse(failed.hasLoaded)
        assertTrue(failed.loadFailed)
        assertTrue(matchRegistrationReducer(failed, MatchRegistrationAction.Reload("retry")).isLoading)
        val missing = matchRegistrationReducer(loading, MatchRegistrationAction.LoadFailure("first", true))
        assertTrue(missing.notFound)
    }
    @Test fun `14-3 error presentation maps server outcomes`() {
        assertEquals(RegistrationErrorPresentation.PROFILE, presentRegistrationError("PLAYER_PROFILE_REQUIRED"))
        assertEquals(RegistrationErrorPresentation.FULL, presentRegistrationError("MATCH_FULL"))
        assertEquals(RegistrationErrorPresentation.CLOSED, presentRegistrationError("INVALID_MATCH_STATE"))
        assertEquals(RegistrationErrorPresentation.CLOSED, presentRegistrationError("MATCH_DATE_IN_PAST"))
        assertEquals(RegistrationErrorPresentation.RETRY, presentRegistrationError("OTHER"))
        assertEquals(RegistrationErrorPresentation.NONE, presentRegistrationError(null))
    }
}
