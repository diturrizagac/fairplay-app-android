package com.iturrizaga.fairplay.ui.components

import com.iturrizaga.fairplay.ui.theme.*
import org.junit.Assert.*
import org.junit.Test

class ButtonAppearanceTest {
    @Test fun enabledDisabledAndLoadingDecisions() {
        assertTrue(isButtonInteractive(true, false))
        assertFalse(isButtonInteractive(false, false))
        assertFalse(isButtonInteractive(true, true))
        assertEquals(1f, buttonOpacity(true, false), 0f)
        assertEquals(DisabledOpacity, buttonOpacity(false, false), 0f)
        assertEquals(1f, buttonOpacity(false, true), 0f)
    }
    @Test fun chipTonesChooseLegibleForegrounds() {
        assertEquals(Label, TagTone.GLASS.foreground)
        listOf(TagTone.CORAL, TagTone.AQUA, TagTone.FLOODLIGHT, TagTone.CLOUD, TagTone.ERROR).forEach {
            assertEquals(Ink, it.foreground)
            assertNotEquals(it.background, it.foreground)
        }
    }
}
