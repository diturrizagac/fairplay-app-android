package com.iturrizaga.fairplay.features.navigation

sealed class NavigationAction {
    data class PresentSheet(val sheet: AppSheet) : NavigationAction()
    data object DismissSheet : NavigationAction()
    data class Push(val route: AppRoute) : NavigationAction()
    data object Pop : NavigationAction()
    /** Closes a screen wherever it is, for answers that arrive after another screen opened on top of it. */
    data class Remove(val route: AppRoute) : NavigationAction()
    data object ClearStack : NavigationAction()
    data object DidNavigate : NavigationAction()
    data object DidPop : NavigationAction()
}
