package com.iturrizaga.fairplay.features.matches

import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.TeamResult

object MatchListPresenter {
    fun registrationLabel(match: Match) = if (match.viewer.isRegistered) R.string.matches_already_registered else R.string.matches_join
    fun highlightSpotsLabel(match: Match) = if (match.spotsLeft > 0) R.string.matches_spots_left else R.string.matches_complete
    fun availabilityLabel(match: Match) = if (match.spotsLeft <= 0) R.string.matches_full else R.string.matches_open
    fun resultLabel(match: Match): Int? = when (match.viewer.result) {
        TeamResult.WIN -> R.string.matches_win
        TeamResult.DRAW -> R.string.matches_draw
        TeamResult.LOSS -> R.string.matches_loss
        null -> null
    }
    fun showFab(state: MatchListState) = state.isAdmin && !(state.filter == MatchListFilter.UPCOMING && state.filter in state.loaded && state.visibleMatches.isEmpty() && state.currentError == null)
}
