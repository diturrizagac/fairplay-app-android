package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import org.junit.Test

class PasswordRecoveryUiTest : UiTest() {
    @Test
    fun invalidCodeThenSuccessfulReset() {
        tap("¿Olvidaste tu contraseña?")
        waitFor("Recupera tu contraseña")
        type("Correo", "player@example.com")
        tap("Enviar código")
        waitFor("Crea una nueva contraseña")
        type("Código", "111111")
        type("Nueva contraseña", "password123")
        type("Repite la contraseña", "password123")
        tap("Actualizar contraseña")
        waitFor("Código inválido o vencido")
        type("Código", "123456")
        tap("Actualizar contraseña")
        waitFor("Contraseña actualizada. Inicia sesión.")
        compose.onNodeWithText("Entrar").assertIsDisplayed()
    }
}
