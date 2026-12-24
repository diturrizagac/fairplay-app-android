package com.iturrizaga.fairplay.features.matchcreation

import java.util.Calendar
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class CalendarPresenterTest {
    private fun day(day: Int) = Calendar.getInstance().apply { set(2027, Calendar.MARCH, day, 12, 0, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis

    @Test fun `NP-09 NP-10 NP-11 NP-12 NP-13 calendar presents past today selection and matches`() {
        assertTrue(presentCalendarDay(day(1), day(2), null, emptyList()).isPast)
        assertTrue(presentCalendarDay(day(2), day(2), null, emptyList()).isToday)
        val selected = presentCalendarDay(day(3), day(2), day(3), listOf(day(3)))
        assertTrue(selected.selected)
        assertTrue(selected.hasMatch)
        assertFalse(selected.isPast)
        assertFalse(presentCalendarDay(day(3), day(2), null, emptyList()).selected)
        assertFalse(presentCalendarDay(day(3), day(2), null, emptyList()).hasMatch)
        assertFalse(presentCalendarControls(day(2), day(2), null).canGoToPreviousMonth)
        assertFalse(presentCalendarControls(day(2), day(2), null).canConfirm)
        val nextMonth = Calendar.getInstance().apply { timeInMillis = day(2); add(Calendar.MONTH, 1) }.timeInMillis
        assertTrue(presentCalendarControls(nextMonth, day(2), day(3)).canGoToPreviousMonth)
        assertTrue(presentCalendarControls(nextMonth, day(2), day(3)).canConfirm)
    }

    @Test fun `NP-04 the chosen time is applied to the chosen day`() {
        val time = Calendar.getInstance().apply { timeInMillis = day(20); set(Calendar.HOUR_OF_DAY, 20); set(Calendar.MINUTE, 30) }.timeInMillis
        val result = Calendar.getInstance().apply { timeInMillis = combineDayAndTime(day(3), time) }
        assertEquals(listOf(2027, Calendar.MARCH, 3, 20, 30, 0),
            listOf(Calendar.YEAR, Calendar.MONTH, Calendar.DAY_OF_MONTH, Calendar.HOUR_OF_DAY, Calendar.MINUTE, Calendar.SECOND).map(result::get))
    }

    @Test fun `NP-04 the week starts on Monday in every language`() {
        val previous = Locale.getDefault()
        try {
            listOf("en", "es").forEach { language ->
                Locale.setDefault(Locale(language))
                assertEquals(0, firstWeekdayOffset(day(1)))
                val february2026 = Calendar.getInstance().apply { set(2026, Calendar.FEBRUARY, 10, 12, 0, 0) }.timeInMillis
                assertEquals(6, firstWeekdayOffset(february2026))
            }
        } finally { Locale.setDefault(previous) }
    }
}
