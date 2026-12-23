package com.iturrizaga.fairplay.features.matchfinish

import com.iturrizaga.fairplay.core.models.Match
import java.util.UUID

sealed class MatchFinishAction {
    data object Reset : MatchFinishAction()
    data class Load(val match: Match) : MatchFinishAction()
    data class SetScore(val teamId: String, val score: Int) : MatchFinishAction()
    data class SetGoals(val teamId: String, val playerId: String, val goals: Int) : MatchFinishAction()
    data object Next : MatchFinishAction()
    data object Back : MatchFinishAction()
    data class Submit(val requestId: String = UUID.randomUUID().toString()) : MatchFinishAction()
    data class Retry(val requestId: String = UUID.randomUUID().toString()) : MatchFinishAction()
    data class SubmitSuccess(val requestId: String, val match: Match) : MatchFinishAction()
    data class SubmitFailure(val requestId: String, val error: String, val eventId: String = UUID.randomUUID().toString()) : MatchFinishAction()
    data object Cancel : MatchFinishAction()
}
