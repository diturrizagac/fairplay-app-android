package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName

class PaymentsUiTest : UiTest() {
    @get:Rule val testName = TestName()

    override fun configureBackend() {
        api.backend.paymentsEnabled = testName.methodName != "paymentControlsAreHidden"
    }

    @Test
    fun organizerSetsFeeAndConfirmsReportedPayment() {
        val match = api.backend.matches.getValue("match-2")
        api.backend.matches[match.id] = match.copy(location = "Cancha cobro")
        signIn()
        openMatch("Cancha cobro")
        waitFor("S/ 10 por jugador")
        tap("Anotarme al partido")
        tap("Sí, anotarme")
        waitFor("Paga tu cupo")
        tap("Ya pagué ✓")
        waitFor("Pago por confirmar")
        assertEquals("reported", api.backend.matches.getValue(match.id).payment?.myStatus)
        waitFor("Cobro de la cancha")
        compose.onNodeWithText("Cobro de la cancha").performScrollTo()
        tap("Cobro de la cancha")
        tap("Editar")
        waitFor("TOTAL CANCHA")
        compose.onNodeWithContentDescription("TOTAL CANCHA").performTextReplacement("1,400")
        waitFor("Ingresa un monto entre S/ 1 y S/ 10000")
        compose.onNodeWithText("Guardar y activar cobro").assertIsNotEnabled()
        compose.onNodeWithContentDescription("TOTAL CANCHA").performTextReplacement("280")
        tap("Guardar y activar cobro")
        waitFor("Pagos")
        waitFor("Reportado")
        compose.onNodeWithText("S/ 0").assertIsDisplayed()
        tap("Jugador 1")
        tap("Confirmar pago")
        waitFor("¿Confirmar este pago?")
        tap("Confirmar")
        waitFor("Pagó")
        waitFor("S/ 10")
        assertEquals(28000, api.backend.matches.getValue(match.id).payment?.summary?.courtTotalCents)
    }

    @Test
    fun paymentControlsAreHidden() {
        val match = api.backend.matches.getValue("match-2")
        api.backend.matches[match.id] = match.copy(location = "Cancha sin cobros")
        signIn()
        openMatch("Cancha sin cobros")
        waitFor("Anotarme al partido")
        compose.onNodeWithText("Cobro de la cancha").assertDoesNotExist()
        compose.onNodeWithText("S/ 10 por jugador").assertDoesNotExist()
        tap("Anotarme al partido")
        tap("Sí, anotarme")
        waitFor("Ya estoy convocado ✓")
        compose.onNodeWithText("Paga tu cupo").assertDoesNotExist()
        compose.onNodeWithContentDescription("Volver").performClick()
        waitFor("Hola, Alex")
        tap("Perfil")
        waitFor("Editar perfil")
        compose.onNodeWithText("Métodos de cobro").assertDoesNotExist()
    }
}
