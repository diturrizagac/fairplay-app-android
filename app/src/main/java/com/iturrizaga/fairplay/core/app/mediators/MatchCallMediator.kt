package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.navigation.NavigationAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState

private val pop = AppAction.Navigation(NavigationAction.Pop)

fun matchCallMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
        is AppAction.MatchRegistration -> when (val a = action.action) {
            is MatchRegistrationAction.ConfirmSuccess -> listOf(
                AppAction.MatchList(MatchListAction.UpdateMatch(a.match)),
                AppAction.MatchList(MatchListAction.MarkRegistered(a.match.id)),
                pop
            )
            is MatchRegistrationAction.Cancel -> listOf(pop)
            else -> emptyList()
        }
        else -> emptyList()
    }

