package com.iturrizaga.fairplay.ui.screens

import com.iturrizaga.fairplay.R
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeTabTest {
    @Test
    fun tabsMapToMatchesPlayersAndProfileInDesignOrder() {
        assertEquals(
            listOf(
                HomeTab.MATCHES to R.string.ds_tab_matches,
                HomeTab.PLAYERS to R.string.tab_players,
                HomeTab.PROFILE to R.string.tab_profile
            ),
            HomeTab.entries.map { it to it.labelRes }
        )
    }
}
