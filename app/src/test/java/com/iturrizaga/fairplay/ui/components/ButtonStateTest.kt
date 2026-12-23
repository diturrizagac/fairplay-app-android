package com.iturrizaga.fairplay.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ButtonStateTest {
    @Test fun loadingAndDisabledButtonsIgnoreTaps() {
        assertTrue(isButtonInteractive(enabled = true, loading = false))
        assertFalse(isButtonInteractive(enabled = false, loading = false))
        assertFalse(isButtonInteractive(enabled = true, loading = true))
        assertFalse(isButtonInteractive(enabled = false, loading = true))
    }
}
