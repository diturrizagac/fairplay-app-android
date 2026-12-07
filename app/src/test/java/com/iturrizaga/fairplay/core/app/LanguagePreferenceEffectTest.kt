package com.iturrizaga.fairplay.core.app

import com.iturrizaga.fairplay.core.localization.Language
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeLanguagePreferenceStore : LanguagePreferenceStore {
    var code: String? = null

    override fun savedLanguageCode(): String? = code
    override fun saveLanguageCode(code: String) {
        this.code = code
    }
}

class LanguagePreferenceEffectTest {
    @Test
    fun settingLanguage_persistsItsLanguageCode() = runBlocking {
        val preferences = FakeLanguagePreferenceStore()

        val actions = languagePreferenceEffect(preferences)(AppState(), AppAction.SetLanguage(Language.SPANISH))

        assertEquals("es", preferences.code)
        assertTrue(actions.isEmpty())
    }
}
