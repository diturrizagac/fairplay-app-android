package com.iturrizaga.fairplay.support

import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.core.network.teams.TeamsAPI

class FakeTeamsAPI : TeamsAPI {
    var previewResult: Result<TeamsPreview> = Result.failure(IllegalStateException("not stubbed"))
    var changeResult: Result<Match> = Result.failure(IllegalStateException("not stubbed"))
    val changes = mutableListOf<Pair<String, List<TeamAssignment>>>()
    val removals = mutableListOf<Pair<String, String>>()
    override suspend fun previewTeams(matchId: String, assignments: List<TeamAssignment>): TeamsPreview = previewResult.getOrThrow()
    override suspend fun updateTeams(matchId: String, assignments: List<TeamAssignment>): Match { changes.add(matchId to assignments); return changeResult.getOrThrow() }
    override suspend fun removePlayer(matchId: String, playerId: String): Match { removals.add(matchId to playerId); return changeResult.getOrThrow() }
}
