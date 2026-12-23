package com.iturrizaga.fairplay.features.matchfinish

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.network.FinishTeamInput

enum class FinishAssignment { COMPLETE, OWN_GOALS }
enum class FinishSaveLabel { SAVE, SAVING }
enum class FinishErrorLabel { OFFLINE, FAILED }

data class MatchFinishState(
    val match: Match? = null,
    val scores: Map<String, Int> = emptyMap(),
    val goals: Map<String, Map<String, Int>> = emptyMap(),
    val scorersStep: Boolean = false,
    val isSubmitting: Boolean = false,
    val requestId: String? = null,
    /** The last request answered on this form. The mediator only leaves the screen for this one. */
    val completedRequestId: String? = null,
    val submittedTeams: List<FinishTeamInput>? = null,
    val error: String? = null,
    val errorEventId: String? = null
) {
    fun score(teamId: String): Int = scores[teamId] ?: 0
    fun goals(teamId: String, playerId: String): Int = goals[teamId]?.get(playerId) ?: 0
    fun goalsSum(teamId: String): Int = goals[teamId]?.values?.sum() ?: 0
    val goalsWithinScores: Boolean get() = match?.teams?.all { goalsSum(it.id) <= score(it.id) } ?: false
    val canSubmit: Boolean get() = match != null && goalsWithinScores && !isSubmitting
    val saveLabel get() = if (isSubmitting) FinishSaveLabel.SAVING else FinishSaveLabel.SAVE
    val errorLabel get() = when (error) { null -> null; "OFFLINE" -> FinishErrorLabel.OFFLINE; else -> FinishErrorLabel.FAILED }
    fun assignment(teamId: String) = if (allGoalsAssigned(teamId)) FinishAssignment.COMPLETE else FinishAssignment.OWN_GOALS
    fun showScorers(teamId: String) = score(teamId) > 0
    fun canDecreaseScore(teamId: String) = !isSubmitting && score(teamId) > 0
    fun canIncreaseScore(teamId: String) = !isSubmitting && score(teamId) < 99
    fun canDecreaseGoal(teamId: String, playerId: String) = !isSubmitting && goals(teamId, playerId) > 0
    fun allGoalsAssigned(teamId: String) = goalsSum(teamId) == score(teamId)
    fun canAddGoal(teamId: String) = !isSubmitting && goalsSum(teamId) < score(teamId)
}
