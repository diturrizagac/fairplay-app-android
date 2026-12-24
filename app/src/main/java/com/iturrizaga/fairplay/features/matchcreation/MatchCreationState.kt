package com.iturrizaga.fairplay.features.matchcreation

import com.iturrizaga.fairplay.core.models.MatchType
import java.util.Calendar
import com.iturrizaga.fairplay.R

data class CreationRequest(val name: String, val date: Long, val location: String, val type: MatchType, val teams: Int)
enum class CreationError { OFFLINE, FORBIDDEN, SERVER }

data class MatchCreationState(
    val matchDates: List<Long> = emptyList(),
    val datesRequest: MatchCreationAction.LoadMatchDates? = null,
    val name: String = "",
    val date: Long = 0,
    val location: String = "",
    val matchType: MatchType = MatchType.FUTBOL_7,
    val numTeams: Int = 2,
    val pending: MatchCreationAction.BeginSubmit? = null,
    val lastRequest: CreationRequest? = null,
    val error: CreationError? = null,
    val showErrors: Boolean = false,
    val validationTime: Long = 0
) {
    val isSubmitting get() = pending != null
    val maxPlayers get() = matchType.playersPerTeam * numTeams
    val canSubmit get() = name.isNotBlank() && location.isNotBlank() && date != 0L && !isSubmitting
    val errorTitleRes: Int? get() = when (error) {
        CreationError.OFFLINE -> R.string.matches_offline
        CreationError.FORBIDDEN -> R.string.matches_forbidden
        CreationError.SERVER -> R.string.matches_create_error
        null -> null
    }
    val errorDetailRes: Int? get() = when (error) {
        CreationError.OFFLINE -> R.string.matches_data_kept
        CreationError.SERVER -> R.string.matches_retry_detail
        else -> null
    }
    val canRetry get() = error != null && error != CreationError.FORBIDDEN && !isSubmitting
    val typeIndex get() = MatchType.entries.indexOf(matchType)
    val teamIndex get() = allowedNumTeams.indexOf(numTeams)
    val nameError get() = showErrors && invalidName()
    val locationError get() = showErrors && invalidLocation()
    val dateError get() = showErrors && invalidDate(validationTime)
    fun invalidName() = name.trim().length !in 1..120
    fun invalidLocation() = location.trim().length !in 1..255
    fun invalidDate(now: Long) = date <= now
    fun request() = CreationRequest(name.trim(), date, location.trim(), matchType, numTeams)
    companion object { val allowedNumTeams = listOf(2, 4) }
}

fun defaultMatchDate(now: Long = System.currentTimeMillis()): Long = Calendar.getInstance().apply {
    timeInMillis = now
    add(Calendar.HOUR_OF_DAY, 1)
    if (get(Calendar.MINUTE) != 0 || get(Calendar.SECOND) != 0 || get(Calendar.MILLISECOND) != 0) add(Calendar.HOUR_OF_DAY, 1)
    set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis
