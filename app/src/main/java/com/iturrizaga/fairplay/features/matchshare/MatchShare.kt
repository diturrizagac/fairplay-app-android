package com.iturrizaga.fairplay.features.matchshare

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.store.Effect
import com.iturrizaga.fairplay.ui.screens.MatchShareContent
import androidx.compose.runtime.Composable

sealed class MatchShareAction {
    data object CopyLink : MatchShareAction()
    data object Share : MatchShareAction()
    data object ShowMatchCall : MatchShareAction()
    data object Close : MatchShareAction()
    data object Reset : MatchShareAction()
    data class Load(val match: Match) : MatchShareAction()
}
data class MatchShareState(val match: Match? = null, val copyEvent: Long = 0)
fun matchShareReducer(state: MatchShareState, action: MatchShareAction): MatchShareState = when (action) {
    MatchShareAction.CopyLink -> state.copy(copyEvent = state.copyEvent + 1)
    MatchShareAction.Share, MatchShareAction.ShowMatchCall, MatchShareAction.Close -> state
    MatchShareAction.Reset -> MatchShareState()
    is MatchShareAction.Load -> MatchShareState(match = action.match)
}
val matchShareEffect: Effect<MatchShareState, MatchShareAction> = { _, _ -> emptyList() }
@Composable fun MatchShareScreen(state: MatchShareState, onAction: (MatchShareAction) -> Unit) { MatchShareContent(state, onAction) }
