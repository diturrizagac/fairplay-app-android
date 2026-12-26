package com.iturrizaga.fairplay.features.navigation

sealed class AppRoute {
    data object PasswordRecovery : AppRoute()
    data object MatchShare : AppRoute()
    data object PaymentSetup : AppRoute()
    data object PaymentStatus : AppRoute()
    data object PaymentMethods : AppRoute()
    data object EditProfile : AppRoute()
    data object Signup : AppRoute()
    data object Onboarding : AppRoute()
    data object PlayerDetail : AppRoute()
    data object MatchRegistration : AppRoute()
    data object MatchCreation : AppRoute()
    data object TeamArrangement : AppRoute()
    data object MatchFinish : AppRoute()
}

val paymentRoutes = setOf(AppRoute.PaymentMethods, AppRoute.PaymentSetup, AppRoute.PaymentStatus)

sealed class AppSheet {
    data object MatchDate : AppSheet()
    data object RegistrationConfirmation : AppSheet()
    data object Waitlist : AppSheet()
    data object UnregisterConfirmation : AppSheet()
    data object Pay : AppSheet()
    data object MovePlayer : AppSheet()
}

data class NavigationState(
    val stack: List<AppRoute> = emptyList(),
    val pendingPush: AppRoute? = null,
    val pendingPop: Boolean = false,
    val sheet: AppSheet? = null
)
