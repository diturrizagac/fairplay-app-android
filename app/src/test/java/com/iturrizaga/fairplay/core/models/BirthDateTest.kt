package com.iturrizaga.fairplay.core.models

import com.iturrizaga.fairplay.core.network.ApiDates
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

    @Test
    fun `limit follows the calendar date of the phone`() {
        // 02:00 in UTC is still the day before in Lima.
        val now = ApiDates.parseDateTime("2026-06-15T02:00:00Z")!!
        assertEquals("2012-06-15", ApiDates.formatDate(latestBirthDate(now, TimeZone.getTimeZone("UTC"))))
        assertEquals("2012-06-14", ApiDates.formatDate(latestBirthDate(now, TimeZone.getTimeZone("America/Lima"))))
    }
}
