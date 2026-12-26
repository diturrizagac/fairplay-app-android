package com.iturrizaga.fairplay.uitests

import android.app.DatePickerDialog
import android.content.DialogInterface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Test
import org.robolectric.shadows.ShadowDialog

class SignUpUiTest : UiTest() {
    private fun fillSignup(email: String) {
        tap("Crear cuenta")
        waitFor("Crea tu cuenta")
        type("Nombre", "Ana")
        type("Correo", email)
        type("Contraseña", "password123")
        type("Repite la contraseña", "different")
        tap("Continuar")
        waitFor("Las contraseñas no coinciden")
        type("Repite la contraseña", "password123")
        tap("Continuar")
    }

    private fun completeOnboarding() {
        waitFor("¿Dónde juegas?")
        compose.onNodeWithText("Siguiente").assertIsNotEnabled()
        tap("Mediocampo")
        tap("Siguiente")
        waitFor("Un poco más de ti")
        compose.onNodeWithText("Empezar a jugar").assertIsNotEnabled()
        tap("Elige tu fecha")
        compose.runOnUiThread {
            val dialog = ShadowDialog.getLatestDialog() as DatePickerDialog
            dialog.datePicker.updateDate(2000, 0, 15)
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick()
        }
        waitFor("15/01/2000")
        tap("Empezar a jugar")
    }

    @Test
    fun takenEmailIsReported() {
        fillSignup("taken@example.com")
        waitFor("Este correo ya tiene una cuenta. Inicia sesión.")
    }

    @Test
    fun signupAndOnboardingOpenMatches() {
        fillSignup("ana@example.com")
        completeOnboarding()
        waitFor("Hola, Ana")
        compose.onNodeWithText("Hola, Ana").assertIsDisplayed()
    }

    @Test
    fun profileFailureOffersRetry() {
        fillSignup("profile@example.com")
        completeOnboarding()
        waitFor("Sin conexión")
        // The fake fails by email, so another one makes the retry work.
        api.backend.user = api.backend.user.copy(email = "ana@example.com")
        tap("Reintentar")
        waitFor("Hola, Ana")
    }
}
