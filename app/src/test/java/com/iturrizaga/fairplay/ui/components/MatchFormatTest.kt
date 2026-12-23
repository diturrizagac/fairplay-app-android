package com.iturrizaga.fairplay.ui.components

import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class MatchFormatTest {
    private val lima = TimeZone.getTimeZone("America/Lima")
    private val wednesdayEvening = 1_764_207_000_000 // Wed 26 Nov 2025, 8:30 pm in Lima

    private fun format(language: String, time: Boolean, capitalize: Boolean = true) =
        formatMatchDate(wednesdayEvening, Locale(language), time, capitalize, lima)

    @Test fun `date and time follow the design in both languages`() {
        assertEquals("Miércoles 8:30 pm", format("es", time = true))
        assertEquals("Wednesday 8:30 pm", format("en", time = true))
    }

    @Test fun `spanish weekday stays lowercase inside a sentence`() =
        assertEquals("miércoles 8:30 pm", format("es", time = true, capitalize = false))

    @Test fun `history date has no periods`() =
        assertEquals("Miércoles 26 nov", format("es", time = false))

    @Test fun `short date and time has no periods`() =
        assertEquals("mié 26 nov · 8:30 pm", formatShortDateTime(wednesdayEvening, Locale("es"), lima))

    @Test fun `whole amounts have no decimals`() {
        assertEquals("10", formatSoles(1000))
        assertEquals("10.50", formatSoles(1050))
    }
}
