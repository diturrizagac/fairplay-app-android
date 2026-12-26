package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamsUiTest : UiTest() {
    @Test
    fun buildRetryMoveAndConfirm() {
        val match = api.backend.matches.getValue("match-teams-retry")
        api.backend.matches[match.id] = match.copy(location = "Cancha equipos")
        signIn()
        openMatch("Cancha equipos")
        waitFor("Armar equipos")
        compose.onNodeWithText("Armar equipos").performScrollTo()
        tap("Armar equipos")
        tap("Armar equipos parejos")
        waitFor("No pudimos armar los equipos")
        tap("Reintentar")
        waitFor("Confirmar equipos")
        tap("Jugador 1")
        tap("Mover al Equipo B")
        waitUntilGone("Mover al Equipo B")
        tap("Confirmar equipos")
        waitFor("Equipos listos")
        assertTrue(api.backend.matches.getValue(match.id).teams[1].members.any { it.playerId == "player-1" })
        compose.onNodeWithText("Equipo 2").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun incompleteMatchCannotBuildTeams() {
        val match = api.backend.matches.getValue("match-2")
        api.backend.matches[match.id] = match.copy(location = "Cancha incompleta")
        signIn()
        openMatch("Cancha incompleta")
        waitFor("Faltan 14")
        waitFor("Armar equipos")
        compose.onNodeWithText("Armar equipos").performScrollTo()
        tap("Armar equipos")
        waitFor("Faltan convocados para armar equipos.")
        compose.onNodeWithText("Armar equipos parejos").assertIsNotEnabled()
    }
}
