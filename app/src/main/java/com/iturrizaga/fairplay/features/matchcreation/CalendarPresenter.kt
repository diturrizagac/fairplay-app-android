package com.iturrizaga.fairplay.features.matchcreation

import java.util.Calendar

data class CalendarDayPresentation(val isPast: Boolean, val isToday: Boolean, val selected: Boolean, val hasMatch: Boolean)

fun presentCalendarDay(day: Long, today: Long, selection: Long?, matches: List<Long>): CalendarDayPresentation {
    fun dayKey(value: Long): Pair<Int, Int> = Calendar.getInstance().run {
        timeInMillis = value
        get(Calendar.YEAR) to get(Calendar.DAY_OF_YEAR)
    }
    val key = dayKey(day)
    val todayKey = dayKey(today)
    return CalendarDayPresentation(
        isPast = key.first < todayKey.first || key.first == todayKey.first && key.second < todayKey.second,
        isToday = key == todayKey,
        selected = selection != null && key == dayKey(selection),
        hasMatch = matches.any { key == dayKey(it) }
    )
}

data class CalendarControlsPresentation(val canGoToPreviousMonth: Boolean, val canConfirm: Boolean)

fun presentCalendarControls(month: Long, today: Long, selection: Long?): CalendarControlsPresentation {
    fun monthIndex(value: Long): Int = Calendar.getInstance().run {
        timeInMillis = value
        get(Calendar.YEAR) * 12 + get(Calendar.MONTH)
    }
    return CalendarControlsPresentation(monthIndex(month) > monthIndex(today), selection != null)
}

/** The day of [day] at the hour and minute of [time]. */
fun combineDayAndTime(day: Long, time: Long): Long {
    val clock = Calendar.getInstance().apply { timeInMillis = time }
    return Calendar.getInstance().apply {
        timeInMillis = day
        set(Calendar.HOUR_OF_DAY, clock.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, clock.get(Calendar.MINUTE))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

/** Empty cells before day 1. The design's week starts on Monday in every language. */
fun firstWeekdayOffset(month: Long): Int = Calendar.getInstance().run {
    timeInMillis = month
    set(Calendar.DAY_OF_MONTH, 1)
    (get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
}
