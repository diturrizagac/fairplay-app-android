package com.iturrizaga.fairplay.core.app

import com.iturrizaga.fairplay.features.passwordrecovery.*
import com.iturrizaga.fairplay.features.matchshare.*
import com.iturrizaga.fairplay.features.paymentsetup.*
import com.iturrizaga.fairplay.features.pay.*
import com.iturrizaga.fairplay.features.paymentstatus.*
import com.iturrizaga.fairplay.features.paymentmethods.*
import com.iturrizaga.fairplay.features.editprofile.*
import com.iturrizaga.fairplay.features.appconfig.*
import com.iturrizaga.fairplay.features.deeplink.*
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.onboarding.OnboardingAction
import com.iturrizaga.fairplay.features.players.PlayerDetailAction
import com.iturrizaga.fairplay.features.players.PlayerListAction
import com.iturrizaga.fairplay.features.profile.ProfileAction
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementAction

sealed class AppAction {
    data class PaymentReported(val eventId: String = java.util.UUID.randomUUID().toString()) : AppAction()
    data object PaymentMessageShown : AppAction()
    data class PaymentPreviousFeeWarning(val eventId: String = java.util.UUID.randomUUID().toString()) : AppAction()
    data class Navigation(val action: NavigationAction) : AppAction()
    data class Auth(val action: AuthAction) : AppAction()
    data class Onboarding(val action: OnboardingAction) : AppAction()
    data class PlayerList(val action: PlayerListAction) : AppAction()
    data class PlayerDetail(val action: PlayerDetailAction) : AppAction()
    data class Profile(val action: ProfileAction) : AppAction()
    data class MatchList(val action: MatchListAction) : AppAction()
    data class MatchRegistration(val action: MatchRegistrationAction) : AppAction()
    data class MatchCreation(val action: MatchCreationAction) : AppAction()
    data class TeamArrangement(val action: TeamArrangementAction) : AppAction()
    data class MatchFinish(val action: MatchFinishAction) : AppAction()
    data class PasswordRecovery(val action: PasswordRecoveryAction) : AppAction()
    data class MatchShare(val action: MatchShareAction) : AppAction()
    data class PaymentSetup(val action: PaymentSetupAction) : AppAction()
    data class Pay(val action: PayAction) : AppAction()
    data class PaymentStatus(val action: PaymentStatusAction) : AppAction()
    data class PaymentMethods(val action: PaymentMethodsAction) : AppAction()
    data class EditProfile(val action: EditProfileAction) : AppAction()
    data class AppConfig(val action: AppConfigAction) : AppAction()
    data class DeepLink(val action: DeepLinkAction) : AppAction()
    data class SetLanguage(val language: Language) : AppAction()
}
