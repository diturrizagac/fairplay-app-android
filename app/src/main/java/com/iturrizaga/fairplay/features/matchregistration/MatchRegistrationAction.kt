package com.iturrizaga.fairplay.features.matchregistration

import com.iturrizaga.fairplay.core.models.Match

sealed class MatchRegistrationAction {
    data class SetPayments(val enabled: Boolean) : MatchRegistrationAction()
    data object Reset : MatchRegistrationAction()
    data class Show(val match: Match, val requestId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data class UpdateMatch(val match: Match) : MatchRegistrationAction()
    data class Reload(val requestId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data class LoadSuccess(val requestId: String, val match: Match) : MatchRegistrationAction()
    data class LoadFailure(val requestId: String, val notFound: Boolean) : MatchRegistrationAction()
    data class Confirm(val requestId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data class ConfirmSuccess(val match: Match) : MatchRegistrationAction()
    data class ConfirmFailure(val error: String, val eventId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data class Unregister(val requestId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data class UnregisterSuccess(val match: Match) : MatchRegistrationAction()
    data class UnregisterFailure(val eventId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data class FinishClosed(val eventId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data class WaitlistRequest(val join: Boolean, val requestId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data class WaitlistSuccess(val requestId: String, val match: Match) : MatchRegistrationAction()
    data class WaitlistFailure(val requestId: String, val join: Boolean, val error: String, val eventId: String = java.util.UUID.randomUUID().toString()) : MatchRegistrationAction()
    data object OpenProfile : MatchRegistrationAction()
    data class ShowPay(val match: Match) : MatchRegistrationAction()
    data class ShowPaymentSetup(val match: Match) : MatchRegistrationAction()
    data class ShowFinish(val match: Match) : MatchRegistrationAction()
    data object Cancel : MatchRegistrationAction()
}
