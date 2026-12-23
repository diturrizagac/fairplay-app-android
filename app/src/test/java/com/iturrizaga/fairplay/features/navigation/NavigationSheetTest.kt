package com.iturrizaga.fairplay.features.navigation

import org.junit.Assert.*
import org.junit.Test

class NavigationSheetTest {
    @Test fun presentsDismissesAndClearsSheet() {
        val presented = navigationReducer(NavigationState(), NavigationAction.PresentSheet(AppSheet.Pay))
        assertEquals(AppSheet.Pay, presented.sheet)
        assertNull(navigationReducer(presented, NavigationAction.DismissSheet).sheet)
        assertNull(navigationReducer(presented, NavigationAction.ClearStack).sheet)
    }
}
