package com.iturrizaga.fairplay.core.models

import java.util.GregorianCalendar
import java.util.TimeZone

const val MINIMUM_PLAYER_AGE = 14

/** UTC midnight for the latest eligible birth date, based on the phone's calendar date. */
fun latestBirthDate(now: Long, zone: TimeZone): Long {
    val local = GregorianCalendar(zone).apply { timeInMillis = now }
    val date = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            local.get(GregorianCalendar.YEAR),
            local.get(GregorianCalendar.MONTH),
            local.get(GregorianCalendar.DAY_OF_MONTH)
        )
        add(GregorianCalendar.YEAR, -MINIMUM_PLAYER_AGE)
    }
    return date.timeInMillis
}
