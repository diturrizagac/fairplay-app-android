package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.iturrizaga.fairplay.core.models.MatchStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class FinishMatchUiTest : UiTest() {
    @Test
    fun scoreScorersAndRetrySave() {
        val match = api.backend.matches.getValue("match-teams-retry")
        val ready = api.backend.matches.getValue("match-5")
        api.backend.matches[match.id] = match.copy(location = "Cancha resultado", status = MatchStatus.READY,
            teams = ready.teams, balance = ready.balance)
        signIn()
        openMatch("Cancha resultado")
        waitFor("Terminar partido")
        compose.onNodeWithText("Terminar partido").performScrollTo()
        tap("Terminar partido")
        waitFor("¿Cómo quedó?")
        waitFor(hasContentDescription("Aumentar para EQUIPO A") and isEnabled())
        compose.onNodeWithContentDescription("Aumentar para EQUIPO A").performClick()
        tap("Siguiente: goleadores")
        waitFor("Goleadores")
        waitFor(hasContentDescription("Aumentar para Jugador 1") and isEnabled())
        compose.onNodeWithContentDescription("Aumentar para Jugador 1").performClick()
        waitFor("1 de 1 asignados ✓")
        compose.onNodeWithContentDescription("Aumentar para Jugador 1").assertIsNotEnabled()
        tap("Guardar resultado")
        waitFor("Sin conexión")
        tap("Reintentar")
        waitFor("Finalizado")
        compose.onNodeWithText("1 – 0").performScrollTo().assertIsDisplayed()
        val saved = api.backend.matches.getValue(match.id)
        assertEquals(MatchStatus.FINISHED, saved.status)
        assertEquals(1, saved.teams[0].score)
        assertEquals(1, saved.teams[0].members.first().goalsScored)
    }
}
