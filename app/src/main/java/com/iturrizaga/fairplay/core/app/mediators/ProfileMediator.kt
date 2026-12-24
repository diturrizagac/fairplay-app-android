package com.iturrizaga.fairplay.core.app.mediators

import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.editprofile.EditProfileAction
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
            is ProfileAction.DeleteAccountSucceeded -> if (state.profile.completedDelete === action.action.request) listOf(AppAction.Auth(AuthAction.AccountDeleted)) else emptyList()
            else -> emptyList()
        }
        is AppAction.EditProfile -> when (val edit = action.action) {
            is EditProfileAction.Open -> listOf(push(AppRoute.EditProfile))
            is EditProfileAction.Back -> if (state.editProfile.pending == null) listOf(AppAction.Navigation(NavigationAction.Pop)) else emptyList()
            is EditProfileAction.Saved -> if (state.editProfile.saved === edit.request) listOf(
                AppAction.Navigation(NavigationAction.Remove(AppRoute.EditProfile)),
                AppAction.PlayerList(PlayerListAction.PlayerSaved(edit.player)),
                AppAction.PlayerList(PlayerListAction.Refresh),
                AppAction.Profile(ProfileAction.ChangesSaved),
                AppAction.EditProfile(EditProfileAction.Reset)
            ) else emptyList()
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

