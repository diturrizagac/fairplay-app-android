package com.iturrizaga.fairplay.features.matchregistration

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.models.MatchStatus

enum class MatchCallButton { JOIN, REGISTERED, FULL, NONE }
enum class MatchCallStatus { OPEN, FULL, READY, FINISHED, OTHER }

data class MatchCallPresentation(
    val status: MatchCallStatus,
    val button: MatchCallButton,
    val showUnregister: Boolean,
    val showOrganizer: Boolean,
    val canArrange: Boolean,
    val showTeams: Boolean,
    val showFinish: Boolean
)

fun presentMatchCall(match: Match, isRegistered: Boolean, isOrganizer: Boolean): MatchCallPresentation {
    val created = match.status == MatchStatus.CREATED
    val full = match.spotsLeft <= 0
    return MatchCallPresentation(
        status = when (match.status) {
            MatchStatus.CREATED -> if (full) MatchCallStatus.FULL else MatchCallStatus.OPEN
            MatchStatus.READY -> MatchCallStatus.READY
            MatchStatus.FINISHED -> MatchCallStatus.FINISHED
            else -> MatchCallStatus.OTHER
        },
        button = when {
            !created -> MatchCallButton.NONE
            isRegistered -> MatchCallButton.REGISTERED
            full -> MatchCallButton.FULL
            else -> MatchCallButton.JOIN
        },
        showUnregister = created && isRegistered,
        showOrganizer = isOrganizer && (created || match.status == MatchStatus.READY),
        canArrange = isOrganizer && (created || match.status == MatchStatus.READY),
        showTeams = !isOrganizer && match.status == MatchStatus.READY,
        showFinish = isOrganizer && match.status == MatchStatus.READY
    )
}

enum class RegistrationErrorPresentation { NONE, RETRY, PROFILE, FULL, CLOSED }

fun presentRegistrationError(error: String?): RegistrationErrorPresentation = when (error) {
    null -> RegistrationErrorPresentation.NONE
    "PLAYER_PROFILE_REQUIRED" -> RegistrationErrorPresentation.PROFILE
    "MATCH_FULL" -> RegistrationErrorPresentation.FULL
    "INVALID_MATCH_STATE", "MATCH_DATE_IN_PAST" -> RegistrationErrorPresentation.CLOSED
    else -> RegistrationErrorPresentation.RETRY
}
