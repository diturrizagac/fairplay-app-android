package com.iturrizaga.fairplay.features.matchregistration

import com.iturrizaga.fairplay.core.models.Match

data class MatchRegistrationState(
    val payments: Boolean = false,
    val match: Match? = null,
    val isLoading: Boolean = false,
    val hasLoaded: Boolean = false,
    val loadFailed: Boolean = false,
    val notFound: Boolean = false,
    val loadRequestId: String? = null,
    val isConfirming: Boolean = false,
    val error: String? = null,
    val requestId: String? = null,
    val isUnregistering: Boolean = false,
    val unregisterRequestId: String? = null,
    val unregisterError: Boolean = false,
    val waitlistRequestId: String? = null,
    val waitlistJoining: Boolean = false,
    val waitlistErrorJoin: Boolean? = null,
    val waitlistErrorEventId: String? = null,
    val errorEventId: String? = null,
    val unregisterErrorEventId: String? = null,
    val finishClosedEventId: String? = null
)
