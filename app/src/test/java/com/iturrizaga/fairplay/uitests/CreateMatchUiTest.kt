package com.iturrizaga.fairplay.uitests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class CreateMatchUiTest : UiTest() {
    @Test
    fun createMatchWithDateAndTime() {
        signIn()
        compose.onNodeWithContentDescription("Nuevo partido").performClick()
        waitFor("Nombre del partido")
        compose.onNodeWithContentDescription("Fecha y hora, Elige fecha y hora").performClick()
        waitFor("Listo")
        compose.onNodeWithContentDescription("Mes siguiente").performClick()
        val date = Calendar.getInstance().apply {
            add(Calendar.MONTH, 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val locale = Locale("es")
        val day = DateFormat.getDateInstance(DateFormat.FULL, locale).format(date.time)
        compose.onNodeWithContentDescription(day, substring = true).performClick()
        compose.onNodeWithText("Hora").performScrollTo().performClick()
        waitFor("Aceptar")
        compose.onNodeWithContentDescription("8 en punto").performClick()
        // The clock shows the minutes only after this. Matches start on the hour by default, so 30 is a change.
        compose.onNodeWithContentDescription("0 minutos").performClick()
        waitFor(hasContentDescription("30 minutos"))
        compose.onNodeWithContentDescription("30 minutos").performClick()
        tap("Aceptar")
        compose.onNodeWithText("Listo").performScrollTo().performClick()
        compose.onNodeWithText("Listo").assertDoesNotExist()
        val chosenDay = SimpleDateFormat("EEE d MMM", locale).format(date.time).replace(".", "")
        compose.onNodeWithContentDescription(chosenDay, substring = true).assertIsDisplayed()
        compose.onNodeWithContentDescription("8:30", substring = true).assertIsDisplayed()
        type("Nombre del partido", "Pichanga de prueba")
        type("Lugar", "Cancha de prueba")
        tap("Crear")
        waitFor("¡Convocatoria lista!")
        compose.onNodeWithText("convocados.pe/m/", substring = true).assertIsDisplayed()
        val created = api.backend.matches.values.single { it.name == "Pichanga de prueba" }
        val sent = Calendar.getInstance().apply { timeInMillis = created.date }
        assertEquals(date.get(Calendar.DAY_OF_YEAR), sent.get(Calendar.DAY_OF_YEAR))
        assertEquals(8, sent.get(Calendar.HOUR))
        assertEquals(30, sent.get(Calendar.MINUTE))
    }
}
