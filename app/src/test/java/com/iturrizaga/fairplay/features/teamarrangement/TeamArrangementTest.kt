package com.iturrizaga.fairplay.features.teamarrangement

import com.iturrizaga.fairplay.core.models.Balance
import com.iturrizaga.fairplay.core.models.MatchStatus
import com.iturrizaga.fairplay.core.models.TeamAssignment
import com.iturrizaga.fairplay.core.models.TeamsPreview
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.support.FakeAPIClient
import com.iturrizaga.fairplay.support.makeMatch
import com.iturrizaga.fairplay.support.makeTeam
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class TeamArrangementTest {
    @Test fun `17-2 uses the server minimum`() {
        val match = makeMatch().copy(registeredCount = 10, minPlayersToArrange = 10)
        assertTrue(TeamArrangementState(match = match).canBalance)
        assertFalse(TeamArrangementState(match = match.copy(registeredCount = 9)).canBalance)
    }

    @Test fun `17-3 second tap does not issue another request`() = runBlocking {
        val match = makeMatch().copy(registeredCount = 14)
        val first = TeamArrangementAction.Balance()
        val second = TeamArrangementAction.Balance()
        val started = teamArrangementReducer(TeamArrangementState(match = match), first)
        val afterSecond = teamArrangementReducer(started, second)
        assertSame(first, afterSecond.balanceRequest)
        assertTrue(teamArrangementEffect(afterSecond, second, FakeAPIClient()).isEmpty())
    }

    @Test fun `18-3 failure keeps teams and permits retry`() {
        val match = makeMatch().copy(registeredCount = 14)
        val started = teamArrangementReducer(TeamArrangementState(match = match), TeamArrangementAction.Balance())
        val failed = teamArrangementReducer(started, TeamArrangementAction.BalanceFailure(started.balanceRequest!!, "NETWORK"))
        assertEquals(match, failed.match)
        assertFalse(failed.isBalancing)
        assertTrue(teamArrangementReducer(failed, TeamArrangementAction.Balance()).isBalancing)
    }

    @Test fun `17-1 17-2 17-3 build state follows server minimum and loading`() {
        val match = makeMatch().copy(registeredCount = 3, minPlayersToArrange = 4)
        val tooFew = TeamArrangementState(match = match)
        assertFalse(presentTeams(tooFew).canBuild)
        val ready = tooFew.copy(match = match.copy(registeredCount = 4))
        assertTrue(presentTeams(ready).canBuild)
        val loading = teamArrangementReducer(ready, TeamArrangementAction.Balance())
        assertFalse(presentTeams(loading).canBuild)
    }

    @Test fun `18-1 18-2 18-3 redo failure preserves teams and uses fresh error event`() {
        val match = makeMatch(status = MatchStatus.READY,
            teams = listOf(makeTeam("a", listOf("p1"))))
            .copy(registeredCount = 14, balance = Balance(82, "fair"))
        val started = teamArrangementReducer(TeamArrangementState(match = match), TeamArrangementAction.Balance())
        assertTrue(presentTeams(started).hasTeams)
        assertEquals(BalanceTone.FAIR, presentTeams(started).tone)
        assertFalse(presentTeams(started).canBuild)
        val failed = teamArrangementReducer(started, TeamArrangementAction.BalanceFailure(started.balanceRequest!!, "NETWORK"))
        assertEquals(match, failed.match)
        val retried = teamArrangementReducer(failed, TeamArrangementAction.Balance())
        val failedAgain = teamArrangementReducer(retried, TeamArrangementAction.BalanceFailure(retried.balanceRequest!!, "NETWORK"))
        assertNotEquals(failed.errorEventId, failedAgain.errorEventId)
        assertEquals(match, failedAgain.match)
    }

    @Test fun `18-1 AC-9 player view is read only and server labels drive tone`() {
        val match = makeMatch(status = MatchStatus.READY,
            teams = listOf(makeTeam("a", listOf("p1"))))
            .copy(registeredCount = 14, balance = Balance(10, "even"))
        val player = TeamArrangementState(match = match, isOrganizer = false)
        assertTrue(presentTeams(player).hasTeams)
        assertFalse(presentTeams(player).showActions)
        assertFalse(presentTeams(player).canBuild)
        assertEquals(BalanceTone.EVEN, presentTeams(player).tone)
        assertEquals(player, teamArrangementReducer(player, TeamArrangementAction.Balance()))
        assertEquals(BalanceTone.UNEVEN, presentTeams(player.copy(match = match.copy(balance = Balance(100, "uneven")))).tone)
    }

    @Test fun `17-3 18-3 retry repeats request and second tap sends nothing`() = kotlinx.coroutines.runBlocking {
        val match = makeMatch().copy(registeredCount = 14)
        val client = FakeAPIClient()
        val first = TeamArrangementAction.Balance()
        val loading = teamArrangementReducer(TeamArrangementState(match = match), first)
        val second = TeamArrangementAction.Balance()
        val unchanged = teamArrangementReducer(loading, second)
        assertTrue(teamArrangementEffect(unchanged, second, client).isEmpty())
        val failure = teamArrangementEffect(loading, first, client).single() as TeamArrangementAction.BalanceFailure
        val failed = teamArrangementReducer(loading, failure)
        client.arrangeTeamsResult = Result.success(match)
        val retry = TeamArrangementAction.Balance()
        val retrying = teamArrangementReducer(failed, retry)
        assertTrue(teamArrangementEffect(retrying, retry, client).single() is TeamArrangementAction.BalanceSuccess)
        assertEquals(listOf(match.id, match.id), client.arrangedMatchIds)
    }
    @Test fun `19-1 AC-5 four teams expose one target per other team and players are read only`() {
        val teams = listOf("a", "b", "c", "d").map { makeTeam(it, listOf("p-$it", "q-$it")) }
        val match = makeMatch(status = MatchStatus.READY, teams = teams)
        val selected = teamArrangementReducer(TeamArrangementState(match = match, isOrganizer = true), TeamArrangementAction.SelectPlayer("p-a"))
        assertEquals(listOf("b", "c", "d"), presentPlayerActions(selected)!!.targets.map { it.id })
        val player = selected.copy(isOrganizer = false, selectedPlayerId = null)
        assertEquals(player, teamArrangementReducer(player, TeamArrangementAction.SelectPlayer("p-a")))
    }

    @Test fun `19-2 AC-6 swap rejects second tap and retry repeats assignments`() = runBlocking {
        val teams = listOf(makeTeam("a", listOf("p1", "p2")), makeTeam("b", listOf("p3", "p4")))
        val match = makeMatch(status = MatchStatus.READY, teams = teams)
        val selected = teamArrangementReducer(TeamArrangementState(match = match, isOrganizer = true), TeamArrangementAction.SelectPlayer("p1"))
        val assignments = listOf(TeamAssignment("p1", "b"), TeamAssignment("p3", "a"))
        val first = TeamArrangementAction.Change(assignments)
        val started = teamArrangementReducer(selected, first)
        val client = FakeAPIClient()
        val second = TeamArrangementAction.Change(assignments)
        assertTrue(teamArrangementEffect(teamArrangementReducer(started, second), second, client).isEmpty())
        val failure = teamArrangementEffect(started, first, client).single() as TeamArrangementAction.ChangeFailure
        val failed = teamArrangementReducer(started, failure)
        assertEquals(first, failed.failedChange)
        val retry = failed.failedChange!!.copy()
        client.teamsAPI.changeResult = Result.success(match)
        val result = teamArrangementEffect(teamArrangementReducer(failed, retry), retry, client).single()
        assertTrue(result is TeamArrangementAction.ChangeSuccess)
        assertEquals(listOf(match.id to assignments, match.id to assignments), client.teamsAPI.changes)
    }

    @Test fun `19-3 AC-7 remove and AC-8 empty team failure preserve selection`() = runBlocking {
        val teams = listOf(makeTeam("a", listOf("p1")), makeTeam("b", listOf("p2")))
        val match = makeMatch(status = MatchStatus.READY, teams = teams)
        val selected = teamArrangementReducer(TeamArrangementState(match = match, isOrganizer = true), TeamArrangementAction.SelectPlayer("p1"))
        val remove = TeamArrangementAction.Change(removePlayerId = "p1")
        val client = FakeAPIClient()
        client.teamsAPI.changeResult = Result.success(match.copy(registeredCount = 0))
        val result = teamArrangementEffect(teamArrangementReducer(selected, remove), remove, client).single() as TeamArrangementAction.ChangeSuccess
        assertEquals(0, result.match.registeredCount)
        assertEquals(listOf(match.id to "p1"), client.teamsAPI.removals)
        val failure = TeamArrangementAction.Change(listOf(TeamAssignment("p1", "b"))).let { teamArrangementReducer(teamArrangementReducer(selected, it), TeamArrangementAction.ChangeFailure(it, "TEAM_WOULD_BE_EMPTY")) }
        assertEquals("p1", failure.selectedPlayerId)
        assertEquals("TEAM_WOULD_BE_EMPTY", failure.changeError)
    }
    @Test fun `19-1 AC-5 preview failures leave actions available`() = runBlocking {
        val teams = listOf(makeTeam("a", listOf("p1", "p2")), makeTeam("b", listOf("p3", "p4")))
        val match = makeMatch(status = MatchStatus.READY, teams = teams)
        val action = TeamArrangementAction.SelectPlayer("p1")
        val state = teamArrangementReducer(TeamArrangementState(match = match, isOrganizer = true), action)
        val result = teamArrangementEffect(state, action, FakeAPIClient()).single() as TeamArrangementAction.PreviewLoaded
        val loaded = teamArrangementReducer(state, result)
        assertNull(loaded.previews!!["b"])
        assertFalse(presentPlayerActions(loaded)!!.busy)
    }

    @Test fun `19-1 AC-8 changed match reloads and shows updated teams`() = runBlocking {
        val teams = listOf(makeTeam("a", listOf("p1", "p2")), makeTeam("b", listOf("p3", "p4")))
        val match = makeMatch(status = MatchStatus.READY, teams = teams)
        val selected = teamArrangementReducer(TeamArrangementState(match = match, isOrganizer = true), TeamArrangementAction.SelectPlayer("p1"))
        val action = TeamArrangementAction.Change(listOf(TeamAssignment("p1", "b")))
        val client = FakeAPIClient()
        client.teamsAPI.changeResult = Result.failure(APIError.Conflict("changed", "INVALID_MATCH_STATE"))
        val updated = match.copy(registeredCount = 3)
        client.getMatchResult = Result.success(updated)
        val started = teamArrangementReducer(selected, action)
        val result = teamArrangementEffect(started, action, client).single()
        val refreshed = teamArrangementReducer(started, result)
        assertEquals(updated, refreshed.match)
        assertTrue(refreshed.refreshed)
    }

    private val ready = makeMatch("a", status = MatchStatus.READY, teams = listOf(makeTeam("t1", listOf("p1")), makeTeam("t2", listOf("p2"))))
        .copy(registeredCount = 14)

    @Test fun `17-1 17-3 the build button shows before there are teams and while building`() {
        val open = TeamArrangementState(match = makeMatch().copy(registeredCount = 14))
        assertTrue(presentTeams(open).showActions)
        assertFalse(presentTeams(open).canEditPlayers)
        assertTrue(presentTeams(teamArrangementReducer(open, TeamArrangementAction.Balance())).showActions)
        assertTrue(presentTeams(open.copy(match = open.match!!.copy(registeredCount = 1))).showNotEnough)
        assertFalse(presentTeams(TeamArrangementState(match = makeMatch(status = MatchStatus.FINISHED))).showActions)
    }

    @Test fun `19-1 19-2 previews cover moves only and a swap sends both players`() = runBlocking {
        val action = TeamArrangementAction.SelectPlayer("p1")
        val state = teamArrangementReducer(TeamArrangementState(match = ready), action)
        val client = FakeAPIClient()
        client.teamsAPI.previewResult = Result.success(TeamsPreview(emptyList(), Balance(91, "even")))
        val loaded = teamArrangementEffect(state, action, client).single() as TeamArrangementAction.PreviewLoaded
        assertEquals(mapOf<String, Int?>("t2" to 91), loaded.values)
        val actions = presentPlayerActions(state)!!
        val target = actions.targets.single()
        assertEquals(listOf(TeamAssignment("p1", "t2")), actions.move(target).assignments)
        assertEquals(listOf(TeamAssignment("p1", "t2"), TeamAssignment("p2", "t1")), actions.swap(target, target.members.single()).assignments)
        assertEquals("p1", actions.remove().removePlayerId)
    }

    @Test fun `AC-8 building teams for a match that changed reloads it`() = runBlocking {
        val client = FakeAPIClient()
        client.arrangeTeamsResult = Result.failure(APIError.Conflict("changed", "INVALID_MATCH_STATE"))
        val finished = ready.copy(status = MatchStatus.FINISHED)
        client.getMatchResult = Result.success(finished)
        val request = TeamArrangementAction.Balance()
        val started = teamArrangementReducer(TeamArrangementState(match = ready), request)
        val result = teamArrangementReducer(started, teamArrangementEffect(started, request, client).single())
        assertEquals(finished, result.match)
        assertTrue(result.refreshed)
        assertFalse(result.isBalancing)
    }

    @Test fun `a late answer for a match left behind changes nothing`() {
        val balance = TeamArrangementAction.Balance()
        val change = TeamArrangementAction.Change(removePlayerId = "p1")
        val other = teamArrangementReducer(TeamArrangementState(match = ready), TeamArrangementAction.Load(makeMatch("b")))
        listOf(
            TeamArrangementAction.BalanceSuccess(balance, ready), TeamArrangementAction.BalanceFailure(balance, "UNKNOWN"),
            TeamArrangementAction.BalanceConflict(balance, ready), TeamArrangementAction.ChangeSuccess(change, ready),
            TeamArrangementAction.ChangeFailure(change, null)
        ).forEach { assertEquals(other, teamArrangementReducer(other, it)) }
    }

    private suspend fun change(error: APIError.Conflict, reloaded: com.iturrizaga.fairplay.core.models.Match? = null): TeamArrangementState {
        val client = FakeAPIClient()
        client.teamsAPI.changeResult = Result.failure(error)
        reloaded?.let { client.getMatchResult = Result.success(it) }
        val selected = teamArrangementReducer(TeamArrangementState(match = ready), TeamArrangementAction.SelectPlayer("p1"))
        val request = presentPlayerActions(selected)!!.let { it.move(it.targets.single()) }
        val started = teamArrangementReducer(selected, request)
        return teamArrangementReducer(started, teamArrangementEffect(started, request, client).single())
    }

    @Test fun `AC-8 a move that empties a team says so and offers no retry`() = runBlocking {
        val actions = presentPlayerActions(change(APIError.Conflict("empty", "TEAM_WOULD_BE_EMPTY")))!!
        assertEquals(R.string.teams_empty, actions.errorLabel)
        assertNull(actions.errorMessage)
        assertFalse(actions.canRetry)
    }

    @Test fun `AC-8 an outdated assignment reloads the match`() = runBlocking {
        val updated = ready.copy(registeredCount = 13)
        val state = change(APIError.Conflict("old", "INVALID_TEAM_ASSIGNMENT"), updated)
        assertEquals(updated, state.match)
        assertTrue(state.refreshed)
        assertNull(state.selectedPlayerId)
    }

    @Test fun `19-1 a late preview for another player changes nothing`() {
        val first = TeamArrangementAction.SelectPlayer("p1")
        val dismissed = teamArrangementReducer(teamArrangementReducer(TeamArrangementState(match = ready), first), TeamArrangementAction.DismissPlayer)
        val second = teamArrangementReducer(dismissed, TeamArrangementAction.SelectPlayer("p2"))
        assertEquals(second, teamArrangementReducer(second, TeamArrangementAction.PreviewLoaded(first, mapOf("t2" to 91))))
    }

    @Test fun `AC-4 nobody leaves or confirms while teams are being built`() {
        val idle = TeamArrangementState(match = ready)
        assertTrue(presentTeams(idle).canLeave)
        assertFalse(presentTeams(teamArrangementReducer(idle, TeamArrangementAction.Balance())).canLeave)
    }
}
