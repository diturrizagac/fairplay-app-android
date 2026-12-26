package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithText
import org.junit.Test

class SignInUiTest : UiTest() {
    @Test
    fun signInShowsErrorsAndOpensMatches() {
        waitFor("Correo")
        compose.onNodeWithText("Entrar").assertIsNotEnabled()
        type("Correo", "wrong@example.com")
        compose.onNodeWithText("Entrar").assertIsNotEnabled()
        type("Contraseña", "password123")
        tap("Entrar")
        waitFor("Correo o contraseña incorrectos")
        compose.onNodeWithText("Correo").assertTextContains("wrong@example.com")
        type("Correo", "offline@example.com")
        tap("Entrar")
        waitFor("Sin conexión")
        type("Correo", "player@example.com")
        tap("Entrar")
        waitFor("Hola, Alex")
        compose.onNodeWithText("Hola, Alex").assertIsDisplayed()
    }

    @Test
    fun languageCanBeChangedOnLogin() {
        waitFor("Inicia sesión")
        tap("English")
        waitFor("Sign in")
        compose.onNodeWithText("Email").assertIsDisplayed()
        tap("Español")
        waitFor("Inicia sesión")
        compose.onNodeWithText("Correo").assertIsDisplayed()
    }
}
