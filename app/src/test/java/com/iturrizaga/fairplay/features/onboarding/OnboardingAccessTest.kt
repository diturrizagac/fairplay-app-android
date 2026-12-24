package com.iturrizaga.fairplay.features.onboarding

import com.iturrizaga.fairplay.core.models.PlayerPosition
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.iturrizaga.fairplay.core.network.APIClient
import com.iturrizaga.fairplay.support.FakeAPIClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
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
        org.junit.Assert.assertEquals(1, calls)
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
        org.junit.Assert.assertEquals(123L, failed.birthDate)
        val edited = onboardingReducer(failed, OnboardingAction.SetBirthDate(456L))
        val retry = onboardingReducer(edited, OnboardingAction.Submit)
        assertTrue(retry.isLoading)
        onboardingEffect(retry, OnboardingAction.Submit, client)
        org.junit.Assert.assertEquals(456L, sent)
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
}
