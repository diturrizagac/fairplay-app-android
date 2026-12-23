package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState

private fun push(route: AppRoute) = AppAction.Navigation(NavigationAction.Push(route))
private val pop = AppAction.Navigation(NavigationAction.Pop)

fun matchesMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
        is AppAction.MatchList -> matchListRoutes(action.action)
        is AppAction.MatchCreation -> when (val a = action.action) {
            is MatchCreationAction.SubmitSuccess -> listOf(AppAction.MatchList(MatchListAction.AddMatch(a.match)), pop)
            is MatchCreationAction.Cancel -> listOf(pop)
            else -> emptyList()
        }
        else -> emptyList()
    }

private fun matchListRoutes(action: MatchListAction): List<AppAction> = when (action) {
    is MatchListAction.ShowRegistration -> listOf(
        AppAction.MatchRegistration(MatchRegistrationAction.Show(action.match)),
        push(AppRoute.MatchRegistration)
    )
    is MatchListAction.ShowCreation -> listOf(push(AppRoute.MatchCreation))
    is MatchListAction.ShowArrangement -> listOf(
        AppAction.TeamArrangement(TeamArrangementAction.Load(action.match)),
        push(AppRoute.TeamArrangement)
    )
    is MatchListAction.ShowFinish -> listOf(
        AppAction.MatchFinish(MatchFinishAction.Load(action.match)),
        push(AppRoute.MatchFinish)
    )
    else -> emptyList()
}
