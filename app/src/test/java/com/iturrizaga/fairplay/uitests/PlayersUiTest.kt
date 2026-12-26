package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Test

class PlayersUiTest : UiTest() {
    @Test
    fun searchClearAndOpenPlayer() {
        signIn()
        tap("Jugadores")
        waitFor("Buscar jugador")
        type("Buscar jugador", "Jugador 2")
        waitUntilGone("Jugador 1")
        compose.onAllNodesWithText("Jugador 2").assertCountEquals(2) // The field and the row.
        type("Buscar jugador", "Sin coincidencias")
        waitFor("Sin resultados para «Sin coincidencias»")
        compose.onNodeWithContentDescription("Borrar búsqueda").performClick()
        waitFor("Jugador 1")
        tap("Jugador 1")
        waitFor("Goles")
        waitFor("Jugador 1")
        compose.onNodeWithText("Jugador 1").assertIsDisplayed()
        compose.onNodeWithContentDescription("Volver").performClick()
        waitFor("Buscar jugador")
    }
}
