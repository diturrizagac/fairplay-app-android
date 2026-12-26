package com.iturrizaga.fairplay.core.models

import java.util.GregorianCalendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class BirthDateTest {
    @Test
    fun `limit uses local date and handles leap day`() {
        val utc = TimeZone.getTimeZone("UTC")
        val now = GregorianCalendar(utc).apply {
            clear()
            set(2028, 1, 29, 2, 0)
        }.timeInMillis
        val expected = GregorianCalendar(utc).apply {
            clear()
            set(2014, 1, 28)
        }.timeInMillis
        assertEquals(expected, latestBirthDate(now, utc))
        val lima = TimeZone.getTimeZone("America/Lima")
        assertEquals(expected, latestBirthDate(now, lima))
    }
}
