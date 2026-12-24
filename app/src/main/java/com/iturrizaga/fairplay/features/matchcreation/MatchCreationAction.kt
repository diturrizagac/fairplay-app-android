package com.iturrizaga.fairplay.features.matchcreation

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchType

sealed class MatchCreationAction {
    class LoadMatchDates(val userId: String) : MatchCreationAction()
    data class MatchDatesLoaded(val request: LoadMatchDates, val dates: List<Long>) : MatchCreationAction()
    data object Reset : MatchCreationAction()
    data class SetName(val name: String) : MatchCreationAction()
    data class SetDate(val date: Long) : MatchCreationAction()
    data class SetLocation(val location: String) : MatchCreationAction()
    data class SetMatchType(val matchType: MatchType) : MatchCreationAction()
    data class SetNumTeams(val numTeams: Int) : MatchCreationAction()
    data class Submit(val now: Long = System.currentTimeMillis()) : MatchCreationAction()
    data object Retry : MatchCreationAction()
    class BeginSubmit(val request: CreationRequest) : MatchCreationAction()
    data class SubmitSuccess(val match: Match) : MatchCreationAction()
    data class SubmitFailure(val error: CreationError) : MatchCreationAction()
    data object Cancel : MatchCreationAction()
}
