package com.iturrizaga.fairplay.core.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.AppEnvironment
import com.iturrizaga.fairplay.core.network.HttpAPIClient
import com.iturrizaga.fairplay.core.session.KeystoreSessionStore
import com.iturrizaga.fairplay.core.session.SessionStore
import com.iturrizaga.fairplay.core.store.Store
import com.iturrizaga.fairplay.core.store.scopedEffect
import com.iturrizaga.fairplay.features.auth.AppSession
import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.auth.AuthState
import com.iturrizaga.fairplay.features.auth.authEffect
import com.iturrizaga.fairplay.features.matchcreation.matchCreationEffect
import com.iturrizaga.fairplay.features.matchfinish.matchFinishEffect
import com.iturrizaga.fairplay.features.matchregistration.matchRegistrationEffect
import com.iturrizaga.fairplay.features.matches.matchListEffect
import com.iturrizaga.fairplay.features.onboarding.onboardingEffect
import com.iturrizaga.fairplay.features.players.playerListEffect
import com.iturrizaga.fairplay.features.profile.profileEffect
import com.iturrizaga.fairplay.features.teamarrangement.teamArrangementEffect
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val languagePreferences = object : LanguagePreferenceStore {
        private val prefs = application.getSharedPreferences("fairplay", android.content.Context.MODE_PRIVATE)

        override fun savedLanguageCode(): String? = prefs.getString(PREF_LANGUAGE, null)

        override fun saveLanguageCode(code: String) {
            prefs.edit().putString(PREF_LANGUAGE, code).apply()
        }
    }

    private val client: APIClient by lazy {
        HttpAPIClient(AppEnvironment.current) { store.state.value.language }
    }

    private val sessionStore: SessionStore = KeystoreSessionStore(application)

    private val store = Store(
        initialState = AppState(
            auth = AuthState(session = AppSession.RESTORING),
            language = languagePreferences.savedLanguage()
        ),
        reducer = ::appReducer,
        effects = listOf(
            languagePreferenceEffect(languagePreferences),
            scopedEffect(
                stateSelector  = { it.auth },
                actionExtractor = { (it as? AppAction.Auth)?.action },
                actionEmbedder  = { AppAction.Auth(it) },
                effect          = { state, action -> authEffect(state, action, client, sessionStore) }
            ),
            scopedEffect(
                stateSelector  = { it.onboarding },
                actionExtractor = { (it as? AppAction.Onboarding)?.action },
                actionEmbedder  = { AppAction.Onboarding(it) },
                effect          = { state, action -> onboardingEffect(state, action, client) }
            ),
            scopedEffect(
                stateSelector  = { it.playerList },
                actionExtractor = { (it as? AppAction.PlayerList)?.action },
                actionEmbedder  = { AppAction.PlayerList(it) },
                effect          = { state, action -> playerListEffect(state, action, client) }
            ),
            scopedEffect(
                stateSelector  = { it.profile },
                actionExtractor = { (it as? AppAction.Profile)?.action },
                actionEmbedder  = { AppAction.Profile(it) },
                effect          = { state, action -> profileEffect(state, action, client) }
            ),
            scopedEffect(
                stateSelector  = { it.matchList },
                actionExtractor = { (it as? AppAction.MatchList)?.action },
                actionEmbedder  = { AppAction.MatchList(it) },
                effect          = { state, action -> matchListEffect(state, action, client) }
            ),
            scopedEffect(
                stateSelector  = { it.matchRegistration },
                actionExtractor = { (it as? AppAction.MatchRegistration)?.action },
                actionEmbedder  = { AppAction.MatchRegistration(it) },
                effect          = { state, action -> matchRegistrationEffect(state, action, client) }
            ),
            scopedEffect(
                stateSelector  = { it.matchCreation },
                actionExtractor = { (it as? AppAction.MatchCreation)?.action },
                actionEmbedder  = { AppAction.MatchCreation(it) },
                effect          = { state, action -> matchCreationEffect(state, action, client) }
            ),
            scopedEffect(
                stateSelector  = { it.teamArrangement },
                actionExtractor = { (it as? AppAction.TeamArrangement)?.action },
                actionEmbedder  = { AppAction.TeamArrangement(it) },
                effect          = { state, action -> teamArrangementEffect(state, action, client) }
            ),
            scopedEffect(
                stateSelector  = { it.matchFinish },
                actionExtractor = { (it as? AppAction.MatchFinish)?.action },
                actionEmbedder  = { AppAction.MatchFinish(it) },
                effect          = { state, action -> matchFinishEffect(state, action, client) }
            ),
            makeMediator()
        )
    )

    val state: StateFlow<AppState> = store.state

    init {
        viewModelScope.launch {
            client.unauthorizedEvents.collect { send(AppAction.Auth(AuthAction.SessionExpired)) }
        }
    }

    fun send(action: AppAction) {
        store.send(action)
    }

    override fun onCleared() {
        super.onCleared()
        store.dispose()
    }
}
