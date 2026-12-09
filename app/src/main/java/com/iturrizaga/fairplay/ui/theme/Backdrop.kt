package com.iturrizaga.fairplay.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

internal fun Modifier.duskBackground(): Modifier = drawWithCache {
    val coralCenter = Offset(size.width * 0.92f, size.height * 0.06f)
    val aquaCenter = Offset(0f, size.height * 0.64f)
    val glowRadius = 520.dp.toPx()
    val coralGlow = Brush.radialGradient(
        0f to Coral.copy(alpha = 0.40f),
        0.7f to Color.Transparent,
        center = coralCenter,
        radius = glowRadius
    )
    val aquaGlow = Brush.radialGradient(
        0f to Aqua.copy(alpha = 0.33f),
        0.7f to Color.Transparent,
        center = aquaCenter,
        radius = glowRadius
    )
    val dusk = Brush.linearGradient(
        0f to Dusk,
        0.7f to Midnight,
        start = Offset.Zero,
        end = Offset(size.height * 0.17f, size.height)
    )
    onDrawBehind {
        drawRect(dusk)
        scale(scaleX = 1f, scaleY = 420f / 520f, pivot = aquaCenter) {
            drawRect(aquaGlow, topLeft = -aquaCenter, size = size * 2f)
        }
        scale(scaleX = 1f, scaleY = 380f / 520f, pivot = coralCenter) {
            drawRect(coralGlow, topLeft = -coralCenter, size = size * 2f)
        }
    }
}
