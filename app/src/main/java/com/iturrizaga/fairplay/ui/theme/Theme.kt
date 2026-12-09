package com.iturrizaga.fairplay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ConvocadosColorScheme = darkColorScheme(
    primary = Coral,
    onPrimary = Midnight,
    secondary = Aqua,
    onSecondary = Midnight,
    tertiary = Floodlight,
    onTertiary = Midnight,
    error = RedCard,
    onError = Midnight,
    background = Midnight,
    onBackground = Cloud,
    surface = Dusk,
    onSurface = Cloud,
    surfaceVariant = Dusk,
    onSurfaceVariant = Cloud.copy(alpha = 0.72f),
    outline = Cloud.copy(alpha = 0.32f)
)

@Composable
fun FairplayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ConvocadosColorScheme,
        typography = Typography,
        shapes = MaterialShapes,
        content = content
    )
}
