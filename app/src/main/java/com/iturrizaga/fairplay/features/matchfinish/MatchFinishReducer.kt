package com.iturrizaga.fairplay.features.matchfinish

import com.iturrizaga.fairplay.core.network.FinishTeamInput

fun matchFinishReducer(state: MatchFinishState, action: MatchFinishAction): MatchFinishState = when (action) {
    is MatchFinishAction.Reset -> MatchFinishState()
    is MatchFinishAction.Load -> MatchFinishState(match = action.match, scores = action.match.teams.associate { it.id to 0 }, goals = action.match.teams.associate { team -> team.id to team.members.associate { it.playerId to 0 } })
    is MatchFinishAction.SetScore -> if (state.isSubmitting || state.match?.teams?.none { it.id == action.teamId } != false) state else {
        val score = action.score.coerceIn(0, 99)
        val goals = if (score < state.goalsSum(action.teamId)) state.goals + (action.teamId to state.goals[action.teamId].orEmpty().mapValues { 0 }) else state.goals
        state.copy(scores = state.scores + (action.teamId to score), goals = goals, error = null)
    }
    // Retry repeats the failed request, so once the result changes only "Guardar resultado" may send.
    is MatchFinishAction.SetGoals -> {
        val team = state.match?.teams?.find { it.id == action.teamId }
        if (state.isSubmitting || team?.members?.none { it.playerId == action.playerId } != false) state else {
            val max = state.score(action.teamId) - state.goalsSum(action.teamId) + state.goals(action.teamId, action.playerId)
            val values = state.goals[action.teamId].orEmpty() + (action.playerId to action.goals.coerceIn(0, max.coerceAtLeast(0)))
            state.copy(goals = state.goals + (action.teamId to values), error = null)
        }
    }
    MatchFinishAction.Next -> if (state.isSubmitting) state else state.copy(scorersStep = true)
    MatchFinishAction.Back -> if (state.isSubmitting) state else state.copy(scorersStep = false, error = null)
    is MatchFinishAction.Submit -> if (!state.canSubmit) state else state.copy(isSubmitting = true, requestId = action.requestId, error = null, submittedTeams = state.match!!.teams.map { FinishTeamInput(it.id, state.score(it.id), state.goals[it.id].orEmpty()) })
    is MatchFinishAction.Retry -> if (state.isSubmitting || state.submittedTeams == null || state.error == null) state else state.copy(isSubmitting = true, requestId = action.requestId, error = null)
    is MatchFinishAction.SubmitSuccess -> if (state.requestId != action.requestId) state else MatchFinishState(completedRequestId = action.requestId)
    is MatchFinishAction.SubmitFailure -> if (state.requestId != action.requestId) state else state.copy(isSubmitting = false, requestId = null, completedRequestId = action.requestId, error = action.error, errorEventId = action.eventId)
    MatchFinishAction.Cancel -> if (state.isSubmitting) state else MatchFinishState()
}
