package com.iturrizaga.fairplay.core.app

import com.iturrizaga.fairplay.core.app.mediators.*
import com.iturrizaga.fairplay.core.store.Effect

fun makeMediator(): Effect<AppState, AppAction> = { state, action ->
    sessionMediator(state, action) +
        accessMediator(state, action) +
        matchesMediator(state, action) +
        matchCallMediator(state, action) +
        teamsMediator(state, action) +
        profileMediator(state, action) +
        paymentsMediator(state, action)
}
