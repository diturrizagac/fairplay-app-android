package com.iturrizaga.fairplay.core.network

import android.content.Context
import com.iturrizaga.fairplay.core.localization.Language
import com.iturrizaga.fairplay.core.session.KeystoreSessionStore
import com.iturrizaga.fairplay.core.session.SessionStore

fun createApiClient(environment: AppEnvironment, language: () -> Language): APIClient =
    HttpAPIClient(environment, language)

fun createSessionStore(context: Context): SessionStore = KeystoreSessionStore(context)
