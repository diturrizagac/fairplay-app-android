package com.iturrizaga.fairplay.core.models

data class FeatureFlags(val payments: Boolean = false, val passwordRecovery: Boolean = false)
data class AppConfig(val features: FeatureFlags = FeatureFlags())
data class TeamPreview(val teamId: String, val averageLevel: Double?)
data class TeamsPreview(val teams: List<TeamPreview>, val balance: Balance)
data class TeamAssignment(val playerId: String, val teamId: String)
data class WaitlistEntry(val matchId: String, val position: Int, val waitlistCount: Int)
