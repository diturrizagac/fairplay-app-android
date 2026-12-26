package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import org.junit.Test

class SignInUiTest : UiTest() {
    @Test fun `signing in opens the matches`() {
        waitFor("Entrar")
        compose.onNodeWithText("Entrar").assertIsNotEnabled()
        type("Correo", "qa@example.com")
        type("Contraseña", "abc12345")
        compose.onNodeWithText("Entrar").assertIsEnabled()
        tap("Entrar")
        waitFor("Partidos")
    }
}
