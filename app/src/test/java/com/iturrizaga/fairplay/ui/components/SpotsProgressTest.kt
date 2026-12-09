package com.iturrizaga.fairplay.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class SpotsProgressTest {
    @Test
    fun reportsOccupiedSpotsAsFractionOfCapacity() {
        assertEquals(0.75f, spotsProgress(3, 4), 0f)
        assertEquals(1f, spotsProgress(4, 4), 0f)
    }

    @Test
    fun capsOutOfRangeCounts() {
        assertEquals(0f, spotsProgress(-1, 14), 0f)
        assertEquals(1f, spotsProgress(15, 14), 0f)
    }

    @Test
    fun missingCapacityShowsAnEmptyBar() {
        assertEquals(0f, spotsProgress(1, 0), 0f)
        assertEquals(0f, spotsProgress(1, -1), 0f)
    }
}
