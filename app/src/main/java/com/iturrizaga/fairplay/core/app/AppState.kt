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
import com.iturrizaga.fairplay.features.auth.AuthState
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationState
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishState
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationState
import com.iturrizaga.fairplay.features.matches.MatchListState
import com.iturrizaga.fairplay.features.navigation.NavigationState
import com.iturrizaga.fairplay.features.onboarding.OnboardingState
import com.iturrizaga.fairplay.features.players.PlayerDetailState
import com.iturrizaga.fairplay.features.players.PlayerListState
import com.iturrizaga.fairplay.features.profile.ProfileState
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementState

data class AppState(
    val paymentReportedId: String? = null,
    val paymentPreviousFeeWarningId: String? = null,
    val navigation: NavigationState = NavigationState(),
    val auth: AuthState = AuthState(),
    val onboarding: OnboardingState = OnboardingState(),
    val playerList: PlayerListState = PlayerListState(),
    val playerDetail: PlayerDetailState = PlayerDetailState(),
    val profile: ProfileState = ProfileState(),
    val matchList: MatchListState = MatchListState(),
    val matchRegistration: MatchRegistrationState = MatchRegistrationState(),
    val matchCreation: MatchCreationState = MatchCreationState(),
    val teamArrangement: TeamArrangementState = TeamArrangementState(),
    val matchFinish: MatchFinishState = MatchFinishState(),
    val passwordRecovery: PasswordRecoveryState = PasswordRecoveryState(),
    val matchShare: MatchShareState = MatchShareState(),
    val paymentSetup: PaymentSetupState = PaymentSetupState(),
    val pay: PayState = PayState(),
    val paymentStatus: PaymentStatusState = PaymentStatusState(),
    val paymentMethods: PaymentMethodsState = PaymentMethodsState(),
    val editProfile: EditProfileState = EditProfileState(),
    val appConfig: AppConfigState = AppConfigState(),
    val deepLink: DeepLinkState = DeepLinkState(),
    val language: Language = Language.system
)
