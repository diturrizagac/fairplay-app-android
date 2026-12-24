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
    data object DismissCreated : MatchShareAction()
    data object Reset : MatchShareAction()
    data class Load(val match: Match, val eventId: String = java.util.UUID.randomUUID().toString()) : MatchShareAction()
}
data class MatchShareState(val match: Match? = null, val copyEvent: Long = 0, val createdEvent: String? = null)
fun matchShareReducer(state: MatchShareState, action: MatchShareAction): MatchShareState = when (action) {
    MatchShareAction.CopyLink -> state.copy(copyEvent = state.copyEvent + 1)
    MatchShareAction.Share, MatchShareAction.ShowMatchCall, MatchShareAction.Close -> state
    MatchShareAction.DismissCreated -> state.copy(createdEvent = null)
    MatchShareAction.Reset -> MatchShareState()
    is MatchShareAction.Load -> MatchShareState(match = action.match, createdEvent = action.eventId)
}
val matchShareEffect: Effect<MatchShareState, MatchShareAction> = { _, _ -> emptyList() }
@Composable fun MatchShareScreen(state: MatchShareState, onAction: (MatchShareAction) -> Unit) { MatchShareContent(state, onAction) }
