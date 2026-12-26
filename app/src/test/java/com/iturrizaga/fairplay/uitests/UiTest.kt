package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import com.iturrizaga.fairplay.MainActivity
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

    @Before fun start() {
        UiTestOverrides.client = api
        UiTestOverrides.sessionStore = MemorySessionStore()
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After fun stop() {
        scenario.close()
        UiTestOverrides.client = null
        UiTestOverrides.sessionStore = null
    }

    protected fun waitFor(text: String) = waitFor(hasText(text))
    protected fun waitFor(matcher: SemanticsMatcher) = compose.waitUntilAtLeastOneExists(matcher, timeoutMillis = 5_000)

    protected fun tap(text: String) {
        waitFor(text)
        compose.onNodeWithText(text).performClick()
    }

    protected fun type(field: String, text: String) {
        waitFor(field)
        compose.onNodeWithText(field).performTextReplacement(text)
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
