package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.iturrizaga.fairplay.core.models.PlayerPosition
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Deleting the account is not here: a text field inside a dialog never becomes idle in Robolectric,
 * with or without this app's components. It works on a device, so the end-to-end tests will cover it.
 */
class ProfileUiTest : UiTest() {
    private fun tapDialog(text: String) {
        val button = hasText(text) and hasAnyAncestor(isDialog()) and isEnabled()
        waitFor(button)
        compose.onNode(button).performClick()
    }

    @Test
    fun editPositionAndSignOut() {
        signIn()
        tap("Perfil")
        tap("Editar perfil")
        waitFor("POSICIÓN PRINCIPAL")
        compose.onAllNodesWithText("Defensa")[0].performClick()
        tap("Guardar cambios")
        waitFor("Cambios guardados")
        compose.onNodeWithText("Defensa").assertIsDisplayed()
        assertEquals(PlayerPosition.DEFENDER, api.backend.players.first { it.id == "player-1" }.position)
        compose.onNodeWithText("Cerrar sesión").performScrollTo().performClick()
        waitFor("¿Cerrar sesión?")
        tapDialog("Cerrar sesión")
        waitFor("Inicia sesión")
    }

    @Test
    fun languageCanBeChanged() {
        signIn()
        tap("Perfil")
        waitFor("Idioma")
        compose.onNode(hasText("Idioma")).performScrollTo().performClick()
        tap("English")
        waitFor("Edit profile")
        // Robolectric keeps the last language for the next tests, so this one ends in Spanish.
        compose.onNode(hasText("Language")).performScrollTo().performClick()
        tap("Español")
        waitFor("Editar perfil")
    }
}
