package com.iturrizaga.fairplay.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassBlurTest {
    @Test
    fun olderAndroidUsesFallback() {
        assertFalse(isGlassBlurAllowed(sdk = 24, lowRam = false))
        assertFalse(isGlassBlurAllowed(sdk = 30, lowRam = false))
    }

    @Test
    fun android12AndLaterAllowBlur() {
        assertTrue(isGlassBlurAllowed(sdk = 31, lowRam = false))
        assertTrue(isGlassBlurAllowed(sdk = 36, lowRam = false))
    }

    @Test
    fun lowRamAlwaysUsesFallback() {
        assertFalse(isGlassBlurAllowed(sdk = 31, lowRam = true))
        assertFalse(isGlassBlurAllowed(sdk = 36, lowRam = true))
    }
}
