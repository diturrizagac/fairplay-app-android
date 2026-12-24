package com.iturrizaga.fairplay.features.profile

import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.core.models.Player
import com.iturrizaga.fairplay.features.auth.AuthUser

data class ProfilePresentation(
    val canEdit: Boolean,
    val showAdmin: Boolean,
    val showPayments: Boolean,
    val selectedLanguage: Language,
    val languages: List<Language>
)

fun profilePresentation(user: AuthUser?, player: Player?, language: Language, payments: Boolean) =
    ProfilePresentation(player != null, user?.isAdmin == true, user?.isAdmin == true && payments,
        language, listOf(Language.SPANISH, Language.ENGLISH))
