package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import com.iturrizaga.fairplay.core.models.MatchStatus
import org.junit.Test

class MatchCallUiTest : UiTest() {
    @Test
    fun joinAndLeaveOpenMatch() {
        val match = api.backend.matches.getValue("match-2")
        api.backend.matches[match.id] = match.copy(location = "Cancha abierta")
        signIn()
        openMatch("Cancha abierta")
        waitFor("Anotarme al partido")
        compose.onNodeWithText("0/14").assertIsDisplayed()
        tap("Anotarme al partido")
        waitFor("¿Te anotas?")
        tap("Sí, anotarme")
        // The match has a fee, so the pay sheet opens by itself.
        waitFor("Paga tu cupo")
        compose.onNodeWithContentDescription("Cerrar hoja").performClick()
        waitFor("Ya estoy convocado ✓")
        compose.onNodeWithText("Paga tu cupo").assertDoesNotExist()
        compose.onNodeWithText("1/14").assertIsDisplayed()
        compose.onNodeWithText("¿No puedes ir? Darte de baja").performScrollTo().performClick()
        waitFor("¿Darte de baja?")
        tap("Darme de baja")
        waitFor("Hola, Alex")
        openMatch("Cancha abierta")
        waitFor("Anotarme al partido")
        compose.onNodeWithText("0/14").assertIsDisplayed()
        compose.onNodeWithContentDescription("Volver").performClick()
        waitFor("Hola, Alex")
    }

    @Test
    fun joinAndLeaveWaitlist() {
        val match = api.backend.matches.getValue("match-4")
        val roster = match.registeredPlayers.map { player ->
            if (player.userId == "user-1") player.copy(userId = "another-user") else player
        }
        api.backend.matches[match.id] = match.copy(location = "Cancha llena", registeredPlayers = roster)
        signIn()
        openMatch("Cancha llena")
        tap("Unirme a la lista de espera")
        waitFor("Estás 1.º en la cola.")
        tap("Salir de la lista de espera")
        waitFor("Unirme a la lista de espera")
        compose.onNodeWithText("Estás 1.º en la cola.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Volver").performClick()
        waitFor("Hola, Alex")
    }

    @Test
    fun cancelledMatchHasNoJoinButton() {
        val match = api.backend.matches.getValue("match-2")
        api.backend.matches[match.id] = match.copy(location = "Cancha cancelada")
        signIn()
        api.backend.matches[match.id] = match.copy(location = "Cancha cancelada", status = MatchStatus.CANCELLED)
        openMatch("Cancha cancelada")
        waitFor("Convocatoria cancelada")
        compose.onNodeWithText("Anotarme al partido").assertDoesNotExist()
        tap("Ver mis partidos")
        waitFor("Hola, Alex")
    }
}
