package com.iturrizaga.fairplay.core.app

import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.core.store.Effect

internal const val PREF_LANGUAGE = "app_language"

interface LanguagePreferenceStore {
    fun savedLanguageCode(): String?
    fun saveLanguageCode(code: String)
}

fun languagePreferenceEffect(preferences: LanguagePreferenceStore): Effect<AppState, AppAction> = { _, action ->
    if (action is AppAction.SetLanguage) {
        preferences.saveLanguageCode(action.language.code)
    }
    emptyList()
}

fun LanguagePreferenceStore.savedLanguage(): Language =
    savedLanguageCode()?.let(Language::fromCode) ?: Language.system
