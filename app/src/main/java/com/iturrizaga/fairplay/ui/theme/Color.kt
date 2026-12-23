package com.iturrizaga.fairplay.ui.theme

import androidx.compose.ui.graphics.Color

val Midnight = Color(0xFF12102B)
val Dusk = Color(0xFF2A2566)
val Coral = Color(0xFFFF5C39)
val Aqua = Color(0xFF2FE0CE)
val Cloud = Color(0xFFF4F2FF)
val Floodlight = Color(0xFFFFD23F)
val RedCard = Color(0xFFFF6B85)
val RedCardBrand = Color(0xFFCF1A42)

// Shared design-system colors and surface tokens.
val Night900 = Color(0xFF0B0A1C)
val Night800 = Midnight
val Night700 = Color(0xFF241F5E)
val Night600 = Dusk
val Ink = Midnight
val Label = Cloud
val LabelSecondary = Cloud.copy(alpha = 0.70f)
val LabelTertiary = Cloud.copy(alpha = 0.45f)
val LabelQuaternary = Cloud.copy(alpha = 0.25f)
val Fill = Cloud.copy(alpha = 0.20f)
val FillSecondary = Cloud.copy(alpha = 0.14f)
val FillTertiary = Cloud.copy(alpha = 0.09f)
val Separator = FillSecondary
val GlassRegular = Color(0xFF221E54).copy(alpha = 0.34f)
val GlassCoral = Coral.copy(alpha = 0.82f)
// Deep red, so light text stays readable on it.
val GlassRed = RedCardBrand.copy(alpha = 0.82f)
val MaterialUltrathin = Color(0xFF1E1A4A).copy(alpha = 0.30f)
val MaterialThin = Color(0xFF1E1A4A).copy(alpha = 0.50f)
val MaterialRegular = Color(0xFF1A1642).copy(alpha = 0.66f)
val MaterialThick = Midnight.copy(alpha = 0.84f)

val GlassRimColor = Color.White.copy(alpha = 0.22f)
val GlassHighlightColor = Color.White.copy(alpha = 0.35f)
val OptionSelected = Coral.copy(alpha = 0.22f)
val DisabledOpacity = 0.4f
val Scrim = Color.Black.copy(alpha = 0.25f)
