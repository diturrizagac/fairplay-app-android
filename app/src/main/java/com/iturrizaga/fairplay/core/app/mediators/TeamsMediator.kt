package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishAction
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.players.PlayerListAction
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState

private val pop = AppAction.Navigation(NavigationAction.Pop)

fun teamsMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
        is AppAction.TeamArrangement -> when (val a = action.action) {
            // Keep the list in sync so going back shows the READY status without a refresh.
            is TeamArrangementAction.BalanceSuccess -> listOf(AppAction.MatchList(MatchListAction.UpdateMatch(a.match)), AppAction.MatchRegistration(MatchRegistrationAction.UpdateMatch(a.match)))
            is TeamArrangementAction.BalanceConflict -> listOf(AppAction.MatchList(MatchListAction.UpdateMatch(a.match)), AppAction.MatchRegistration(MatchRegistrationAction.UpdateMatch(a.match)))
            is TeamArrangementAction.ChangeSuccess -> listOf(AppAction.MatchList(MatchListAction.UpdateMatch(a.match)), AppAction.MatchRegistration(MatchRegistrationAction.UpdateMatch(a.match)))
            is TeamArrangementAction.Close -> listOf(pop)
            else -> emptyList()
        }
        is AppAction.MatchFinish -> when (val a = action.action) {
            // Finishing changes every player's stats, so the player list must be reloaded.
            is MatchFinishAction.SubmitSuccess -> listOf(
                AppAction.MatchList(MatchListAction.UpdateMatch(a.match)),
                AppAction.PlayerList(PlayerListAction.Refresh)
            ) + if (state.matchFinish.completedRequestId == a.requestId) returnToMatchCall(state, a.match) + AppAction.MatchRegistration(MatchRegistrationAction.UpdateMatch(a.match)) else emptyList()
            is MatchFinishAction.SubmitFailure -> {
                val match = state.matchFinish.match
                if (a.error != "CONFLICT" || match == null || state.matchFinish.completedRequestId != a.requestId) emptyList()
                else returnToMatchCall(state, match) +
                    (if (finishIsOnTop(state)) listOf(AppAction.MatchRegistration(MatchRegistrationAction.FinishClosed()), AppAction.MatchRegistration(MatchRegistrationAction.Reload())) else emptyList()) +
                    listOf(AppAction.MatchList(MatchListAction.Refresh), AppAction.MatchFinish(MatchFinishAction.Reset))
            }
            is MatchFinishAction.Cancel -> if (state.matchFinish.isSubmitting) emptyList() else listOf(pop)
            else -> emptyList()
        }
        else -> emptyList()
    }

private fun finishIsOnTop(state: AppState) = state.navigation.stack.lastOrNull() == AppRoute.MatchFinish

/** The finish form also opens from the match list, where there is no match call under it to go back to. */
private fun returnToMatchCall(state: AppState, match: Match): List<AppAction> {
    val close = AppAction.Navigation(NavigationAction.Remove(AppRoute.MatchFinish))
    val callIsUnder = state.navigation.stack.dropLast(1).lastOrNull() == AppRoute.MatchRegistration && state.matchRegistration.match?.id == match.id
    if (!finishIsOnTop(state) || callIsUnder) return listOf(close)
    return listOf(close, AppAction.MatchRegistration(MatchRegistrationAction.Show(match)), AppAction.Navigation(NavigationAction.Push(AppRoute.MatchRegistration)))
}
