package com.iturrizaga.fairplay.uitests

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.iturrizaga.fairplay.MainActivity
import com.iturrizaga.fairplay.core.app.PREF_LANGUAGE
import com.iturrizaga.fairplay.core.network.UiTestOverrides
import com.iturrizaga.fairplay.core.session.SessionStore
import com.iturrizaga.fairplay.fakes.ContractFakeAPIClient
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Starts the whole app on the JVM with the fake API and no saved session. Texts are checked in Spanish. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
abstract class UiTest {
    @get:Rule val compose = createEmptyComposeRule()
    protected val api = ContractFakeAPIClient()
    private lateinit var scenario: ActivityScenario<MainActivity>

    protected open fun configureBackend() {}

    @Before fun start() {
        configureBackend()
        UiTestOverrides.client = api
        UiTestOverrides.sessionStore = MemorySessionStore()
        // Without a saved language the app follows the JVM's default, which another test can change.
        ApplicationProvider.getApplicationContext<Application>()
            .getSharedPreferences("fairplay", Context.MODE_PRIVATE)
            .edit()
            .putString(PREF_LANGUAGE, "es")
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After fun stop() {
        scenario.close()
        UiTestOverrides.client = null
        UiTestOverrides.sessionStore = null
    }

    protected fun waitFor(text: String) = waitFor(hasText(text))
    protected fun waitFor(matcher: SemanticsMatcher) {
        try {
            compose.waitUntilAtLeastOneExists(matcher, timeoutMillis = 5_000)
        } catch (e: ComposeTimeoutException) {
            val screen = compose.onAllNodes(isRoot()).printToString(maxDepth = Int.MAX_VALUE)
            throw AssertionError("${matcher.description} is not on screen:\n$screen", e)
        }
    }

    protected fun waitUntilGone(text: String) {
        compose.waitUntilDoesNotExist(hasText(text), timeoutMillis = 5_000)
    }

    /** The state changes outside the test's clock, so a button can take a moment to become enabled. */
    protected fun tap(text: String) {
        waitFor(hasText(text) and isEnabled())
        compose.onNodeWithText(text).performClick()
    }

    protected fun type(field: String, text: String) {
        waitFor(field)
        compose.onNodeWithText(field).performTextReplacement(text)
    }

    protected fun signIn() {
        type("Correo", "player@example.com")
        type("Contraseña", "password123")
        tap("Entrar")
        waitFor("Hola, Alex")
        waitFor("CONVOCATORIA ABIERTA")
    }

    protected fun openMatch(location: String) {
        val row = hasText(location, substring = true)
        compose.onNode(hasScrollAction()).performScrollToNode(row)
        compose.onNode(row).performClick()
    }
}

private class MemorySessionStore : SessionStore {
    private var token: String? = null
    override fun loadToken(): String? = token
    override fun save(token: String) {
        this.token = token
    }
    override fun clear() {
        token = null
    }
}
