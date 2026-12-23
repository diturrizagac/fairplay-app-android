package com.iturrizaga.fairplay.features.matchshare

import androidx.compose.runtime.Composable
import com.iturrizaga.fairplay.core.store.Effect

sealed class MatchShareAction {
    data object Reset : MatchShareAction()
    data class Load(val match: com.iturrizaga.fairplay.core.models.Match) : MatchShareAction()
}
data class MatchShareState(val placeholder: Unit = Unit)
fun matchShareReducer(state: MatchShareState, action: MatchShareAction): MatchShareState = when (action) {
    MatchShareAction.Reset -> MatchShareState()
    is MatchShareAction.Load -> state
}
val matchShareEffect: Effect<MatchShareState, MatchShareAction> = { _, _ -> emptyList() }
@Composable fun MatchShareScreen() { }
