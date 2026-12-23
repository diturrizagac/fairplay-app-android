package com.iturrizaga.fairplay.ui.components

import androidx.compose.ui.graphics.compositeOver
import com.iturrizaga.fairplay.ui.theme.*
import org.junit.Assert.assertEquals
import org.junit.Test

class SurfaceFillTest {
    @Test fun translucencyRequiresAnActualBlur() {
        assertEquals(GlassRegular, surfaceFill(true, true, false, GlassRegular))
        assertEquals(Night700, surfaceFill(false, true, false, GlassRegular))
        assertEquals(Night700, surfaceFill(true, false, false, GlassRegular))
        assertEquals(Night700, surfaceFill(true, true, true, MaterialRegular))
    }
    @Test fun tintedFallbackPreservesContrast() {
        assertEquals(Coral, surfaceFill(true, false, false, GlassCoral))
        assertEquals(GlassRed.compositeOver(Night700), surfaceFill(true, true, true, GlassRed))
        assertEquals(GlassRed, surfaceFill(true, true, false, GlassRed))
    }
}
