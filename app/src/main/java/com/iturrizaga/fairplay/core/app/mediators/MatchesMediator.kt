package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matchshare.MatchShareAction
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
        is AppAction.MatchList -> matchListRoutes(state, action.action)
        is AppAction.MatchCreation -> when (val a = action.action) {
            is MatchCreationAction.SubmitSuccess -> listOf(AppAction.MatchList(MatchListAction.AddMatch(a.match)), pop, AppAction.MatchShare(MatchShareAction.Load(a.match)), push(AppRoute.MatchShare))
            is MatchCreationAction.Cancel -> if (state.matchCreation.isSubmitting) emptyList() else listOf(pop)
            else -> emptyList()
        }
        is AppAction.MatchShare -> when (action.action) {
            MatchShareAction.ShowMatchCall -> state.matchShare.match?.let { listOf(pop, AppAction.MatchRegistration(MatchRegistrationAction.Show(it)), push(AppRoute.MatchRegistration), AppAction.MatchShare(MatchShareAction.Reset)) } ?: emptyList()
            MatchShareAction.Close -> listOf(pop, AppAction.MatchShare(MatchShareAction.Reset))
            else -> emptyList()
        }
        else -> emptyList()
    }

private fun matchListRoutes(state: AppState, action: MatchListAction): List<AppAction> = when (action) {
    is MatchListAction.ShowRegistration -> listOf(
        AppAction.MatchRegistration(MatchRegistrationAction.Show(action.match)),
        push(AppRoute.MatchRegistration)
    )
    is MatchListAction.ShowCreation -> listOf(push(AppRoute.MatchCreation))
    is MatchListAction.ShowArrangement -> listOf(
        AppAction.TeamArrangement(TeamArrangementAction.Load(action.match, state.auth.currentUser?.isAdmin == true)),
        push(AppRoute.TeamArrangement)
    )
    is MatchListAction.ShowFinish -> listOf(
        AppAction.MatchFinish(MatchFinishAction.Load(action.match)),
        push(AppRoute.MatchFinish)
    )
    else -> emptyList()
}
