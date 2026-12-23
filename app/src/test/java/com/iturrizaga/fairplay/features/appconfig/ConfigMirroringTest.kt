package com.iturrizaga.fairplay.features.appconfig

import com.iturrizaga.fairplay.core.app.*
import com.iturrizaga.fairplay.core.app.mediators.sessionMediator
import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.features.auth.AuthAction
import org.junit.Assert.*
import org.junit.Test

class ConfigMirroringTest {
    @Test fun flagsAreMirroredAndSurviveLogoutAndFailedReload() {
        var state = appReducer(AppState(), AppAction.AppConfig(AppConfigAction.Load))
        val loaded = AppAction.AppConfig(AppConfigAction.Loaded(AppConfig(FeatureFlags(true, true)), state.appConfig.generation))
        state = appReducer(state, loaded)
        sessionMediator(state, loaded).forEach { state = appReducer(state, it) }
        assertTrue(state.auth.passwordRecovery)
        assertTrue(state.matchRegistration.payments)
        assertTrue(state.profile.payments)
        val logout = AppAction.Auth(AuthAction.Logout)
        state = appReducer(state, logout)
        sessionMediator(state, logout).forEach { state = appReducer(state, it) }
        state = appReducer(state, AppAction.AppConfig(AppConfigAction.Load))
        state = appReducer(state, AppAction.AppConfig(AppConfigAction.Failed(state.appConfig.generation)))
        assertTrue(state.appConfig.config.features.payments)
        assertTrue(state.auth.passwordRecovery)
        assertTrue(state.matchRegistration.payments)
        assertTrue(state.profile.payments)
        val stale = AppAction.AppConfig(AppConfigAction.Loaded(AppConfig(), state.appConfig.generation - 1))
        assertTrue(sessionMediator(state, stale).isEmpty())
    }
}
