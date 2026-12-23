package com.iturrizaga.fairplay.core.app.mediators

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
            ) + (if (state.navigation.stack.dropLast(1).lastOrNull() == AppRoute.MatchRegistration) listOf(AppAction.MatchRegistration(MatchRegistrationAction.Show(a.match))) else emptyList()) + pop
            is MatchFinishAction.SubmitFailure -> if (a.error == "CONFLICT") listOf(AppAction.MatchRegistration(MatchRegistrationAction.FinishClosed()), AppAction.MatchRegistration(MatchRegistrationAction.Reload()), AppAction.MatchFinish(MatchFinishAction.Reset), pop) else emptyList()
            is MatchFinishAction.Cancel -> if (state.matchFinish.isSubmitting) emptyList() else listOf(pop)
            else -> emptyList()
        }
        else -> emptyList()
    }

