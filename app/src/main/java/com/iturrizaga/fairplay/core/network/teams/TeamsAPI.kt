package com.iturrizaga.fairplay.core.network.teams

import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.core.network.HttpCoreAPI
import com.iturrizaga.fairplay.core.network.HttpTransport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

interface TeamsAPI {
    suspend fun previewTeams(matchId: String, assignments: List<TeamAssignment>): TeamsPreview
    suspend fun updateTeams(matchId: String, assignments: List<TeamAssignment>): Match
    suspend fun removePlayer(matchId: String, playerId: String): Match
}

internal fun assignmentBody(assignments: List<TeamAssignment>): JSONObject = JSONObject().put("assignments", JSONArray().apply {
    assignments.forEach { put(JSONObject().put("player_id", it.playerId).put("team_id", it.teamId)) }
})

internal fun JSONObject.toTeamsPreview(): TeamsPreview {
    val entries = getJSONArray("teams")
    val balance = getJSONObject("balance")
    return TeamsPreview((0 until entries.length()).map { i -> entries.getJSONObject(i).let {
        TeamPreview(it.getString("team_id"), if (it.isNull("average_level")) null else it.getDouble("average_level"))
    } }, Balance(balance.getInt("percent"), balance.getString("label")))
}

class HttpTeamsAPI(private val transport: HttpTransport) : TeamsAPI {
    override suspend fun previewTeams(matchId: String, assignments: List<TeamAssignment>): TeamsPreview = withContext(Dispatchers.IO) {
        transport.postObject("/matches/$matchId/teams/preview", assignmentBody(assignments)).toTeamsPreview()
    }
    override suspend fun updateTeams(matchId: String, assignments: List<TeamAssignment>): Match = withContext(Dispatchers.IO) {
        with(HttpCoreAPI(transport)) { transport.patchObject("/matches/$matchId/teams", assignmentBody(assignments)).toMatch() }
    }
    override suspend fun removePlayer(matchId: String, playerId: String): Match = withContext(Dispatchers.IO) {
        with(HttpCoreAPI(transport)) { transport.deleteObject("/matches/$matchId/players/$playerId").toMatch() }
    }
}
