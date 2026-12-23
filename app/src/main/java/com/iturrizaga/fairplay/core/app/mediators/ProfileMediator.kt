package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.players.PlayerDetailAction
import com.iturrizaga.fairplay.features.players.PlayerListAction
import com.iturrizaga.fairplay.features.profile.ProfileAction

import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState

private fun push(route: AppRoute) = AppAction.Navigation(NavigationAction.Push(route))

fun profileMediator(state: AppState, action: AppAction): List<AppAction> =
    when (action) {
        is AppAction.Profile -> when (action.action) {
            is ProfileAction.DeleteAccountSucceeded -> listOf(AppAction.Auth(AuthAction.AccountDeleted))
            else -> emptyList()
        }
        is AppAction.PlayerList -> when (val a = action.action) {
            is PlayerListAction.ShowDetail -> listOf(
                AppAction.PlayerDetail(PlayerDetailAction.Load(a.player)),
                push(AppRoute.PlayerDetail)
            )
            else -> emptyList()
        }
        else -> emptyList()
    }

