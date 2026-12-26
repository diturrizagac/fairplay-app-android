package com.iturrizaga.fairplay.core.network

import android.content.Context
import com.iturrizaga.fairplay.BuildConfig
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.core.session.KeystoreSessionStore
import com.iturrizaga.fairplay.core.session.SessionStore
import com.iturrizaga.fairplay.fakes.ContractFakeAPIClient

/** Set by the UI tests before the app starts. Debug builds only. */
object UiTestOverrides {
    var client: APIClient? = null
    var sessionStore: SessionStore? = null
}

fun createApiClient(environment: AppEnvironment, language: () -> Language): APIClient =
    UiTestOverrides.client
        ?: if (BuildConfig.FAIRPLAY_API == "fake") ContractFakeAPIClient() else HttpAPIClient(environment, language)

fun createSessionStore(context: Context): SessionStore = UiTestOverrides.sessionStore ?: KeystoreSessionStore(context)
