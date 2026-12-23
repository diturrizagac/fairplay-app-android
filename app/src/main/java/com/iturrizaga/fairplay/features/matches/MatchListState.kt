package com.iturrizaga.fairplay.features.matches

import com.iturrizaga.fairplay.core.models.Match

enum class MatchListFilter { UPCOMING, HISTORY }

data class MatchListState(
    val matches: List<Match> = emptyList(),
    val isLoading: Boolean = false,
    val loaded: Set<MatchListFilter> = emptySet(),
    val pending: Map<MatchListFilter, MatchListAction.BeginFetch> = emptyMap(),
    val errors: Map<MatchListFilter, String> = emptyMap(),
    val error: String? = null,
    val registeredMatchIds: Set<String> = emptySet(),
    val filter: MatchListFilter = MatchListFilter.UPCOMING,
    // Mirrored from AuthState by the mediator so the list can show admin
    // actions and registration status without reaching outside its scope.
    val currentUserId: String? = null,
    val isAdmin: Boolean = false
) {
    val visibleMatches: List<Match>
        get() = when (filter) {
            MatchListFilter.UPCOMING -> matches.filter { it.isUpcoming }.sortedBy { it.date }
            MatchListFilter.HISTORY -> matches.filter { it.status == com.iturrizaga.fairplay.core.models.MatchStatus.FINISHED }.sortedByDescending { it.date }
        }

    val highlighted: Match? get() = if (filter == MatchListFilter.UPCOMING) visibleMatches.firstOrNull { it.spotsLeft > 0 } ?: visibleMatches.firstOrNull() else null
    val loadingCurrent: Boolean get() = filter in pending
    val currentError: String? get() = errors[filter]

    /** Registration comes from each match's roster, so it survives restarts. */
    fun syncingRegistrations(updated: List<Match>): MatchListState {
        val userId = currentUserId ?: return this
        var ids = registeredMatchIds
        for (match in updated) {
            ids = if (match.registeredPlayers.any { it.userId == userId }) ids + match.id else ids - match.id
        }
        return copy(registeredMatchIds = ids)
    }
}
