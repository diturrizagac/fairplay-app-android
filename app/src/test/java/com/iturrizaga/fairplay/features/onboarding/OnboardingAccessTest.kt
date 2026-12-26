package com.iturrizaga.fairplay.features.onboarding

import com.iturrizaga.fairplay.core.models.PlayerPosition
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.core.network.APIError
import com.iturrizaga.fairplay.support.FakeAPIClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.yield
import kotlinx.coroutines.runBlocking

class OnboardingAccessTest {
    @Test fun `SU-08 account creation feedback is a new event only for signup`() {
        val user = com.iturrizaga.fairplay.support.makeUser(playerId = null)
        val first = onboardingReducer(OnboardingState(), OnboardingAction.Setup(user, "token", true))
        val second = onboardingReducer(OnboardingState(), OnboardingAction.Setup(user, "token", true))
        assertNotNull(first.accountCreatedEvent)
        assertNotEquals(first.accountCreatedEvent, second.accountCreatedEvent)
        assertNull(onboardingReducer(first, OnboardingAction.DismissAccountCreated).accountCreatedEvent)
        assertNull(onboardingReducer(OnboardingState(), OnboardingAction.Setup(user, "token")).accountCreatedEvent)
    }

    @Test fun `06-3 second submit while pending sends no request`() = runBlocking<Unit> {
        val started = CompletableDeferred<Unit>()
        val finish = CompletableDeferred<Unit>()
        var calls = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun createPlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long): String {
                calls++
                started.complete(Unit)
                finish.await()
                return "player"
            }
        }
        val state = onboardingReducer(OnboardingState(position = PlayerPosition.FORWARD, birthDate = 123L), OnboardingAction.Submit)
        val first = async { onboardingEffect(state, OnboardingAction.Submit, client) }
        started.await()
        assertTrue(onboardingEffect(state, OnboardingAction.Submit, client).isEmpty())
        assertEquals(1, calls)
        finish.complete(Unit)
        first.await()
    }

    @Test fun `06-4 06-5 failure keeps the choices and retry sends the current ones`() = runBlocking<Unit> {
        var sent: Long? = null
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun createPlayerProfile(position: PlayerPosition, secondaryPosition: PlayerPosition?, birthDate: Long): String {
                sent = birthDate
                return "player"
            }
        }
        val sending = onboardingReducer(OnboardingState(position = PlayerPosition.FORWARD, birthDate = 123L), OnboardingAction.Submit)
        val failed = onboardingReducer(sending, OnboardingAction.SubmitFailure(PROFILE_OFFLINE))
        assertFalse(failed.isLoading)
        assertEquals(123L, failed.birthDate)
        val edited = onboardingReducer(failed, OnboardingAction.SetBirthDate(456L))
        val retry = onboardingReducer(edited, OnboardingAction.Submit)
        assertTrue(retry.isLoading)
        onboardingEffect(retry, OnboardingAction.Submit, client)
        assertEquals(456L, sent)
    }

    @Test fun `05-1 no position disables next`() {
        assertFalse(OnboardingState().canContinue(0))
    }

    @Test fun `05-2 selected position enables next`() {
        assertTrue(OnboardingState(position = PlayerPosition.FORWARD).canContinue(0))
    }

    @Test fun `06-1 missing date disables submission`() {
        val state = OnboardingState(position = PlayerPosition.FORWARD)
        assertFalse(state.canContinue(1))
        assertFalse(onboardingReducer(state, OnboardingAction.Submit).isLoading)
    }

    @Test fun `06-2 date enables submission and 06-3 loading disables it`() {
        val state = OnboardingState(position = PlayerPosition.FORWARD, birthDate = 1L)
        assertTrue(state.canContinue(1))
        val loading = onboardingReducer(state, OnboardingAction.Submit)
        assertTrue(loading.isLoading)
        assertFalse(loading.canContinue(1))
    }
    @Test fun `validation failure is tied to the request and selected date`() = runBlocking {
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun createPlayerProfile(
                position: PlayerPosition,
                secondaryPosition: PlayerPosition?,
                birthDate: Long
            ): String = throw APIError.Conflict("invalid", "VALIDATION_ERROR", 422)
        }
        val initial = OnboardingState(position = PlayerPosition.FORWARD, birthDate = 123L)
        val sending = onboardingReducer(initial, OnboardingAction.Submit)
        val failure = onboardingEffect(sending, OnboardingAction.Submit, client).single() as OnboardingAction.SubmitFailure
        assertEquals(PROFILE_MINIMUM_AGE, failure.error)
        val failed = onboardingReducer(sending, failure)
        assertEquals(PROFILE_MINIMUM_AGE, failed.error)
        assertNull(onboardingReducer(failed, OnboardingAction.SetBirthDate(456L)).error)
        assertEquals(initial, onboardingReducer(initial, failure))
        val changed = onboardingReducer(sending, OnboardingAction.SetBirthDate(456L))
        assertNull(onboardingReducer(changed, failure).error)
    }

    @Test fun `a late answer does not touch the new session and does not block its request`() = runBlocking<Unit> {
        val finish = CompletableDeferred<Unit>()
        var calls = 0
        val client = object : APIClient by FakeAPIClient() {
            override suspend fun createPlayerProfile(
                position: PlayerPosition,
                secondaryPosition: PlayerPosition?,
                birthDate: Long
            ): String {
                calls++
                if (calls == 1) finish.await()
                return "player-$calls"
            }
        }
        val filled = OnboardingState(position = PlayerPosition.FORWARD, birthDate = 123L)
        val old = onboardingReducer(filled, OnboardingAction.Submit)
        val late = async { onboardingEffect(old, OnboardingAction.Submit, client) }
        yield()
        val current = onboardingReducer(filled, OnboardingAction.Submit)
        val answer = onboardingEffect(current, OnboardingAction.Submit, client).single()
        assertFalse(onboardingReducer(current, answer).isLoading)
        finish.complete(Unit)
        assertEquals(current, onboardingReducer(current, late.await().single()))
    }
}
