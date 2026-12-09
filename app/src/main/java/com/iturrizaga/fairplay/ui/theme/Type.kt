package com.iturrizaga.fairplay.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.iturrizaga.fairplay.R

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
    Font(R.font.inter_black, FontWeight.Black)
)

private fun interStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    tracking: Double = 0.0
) = TextStyle(
    fontFamily = Inter,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = weight,
    letterSpacing = tracking.sp
)

val Typography = Typography(
    displayLarge = interStyle(56, 62, FontWeight.Black, -1.68),
    displayMedium = interStyle(42, 46, FontWeight.Black, -1.26),
    displaySmall = interStyle(34, 38, FontWeight.Black, -1.02),
    headlineLarge = interStyle(30, 33, FontWeight.Black, -0.9),
    headlineMedium = interStyle(26, 30, FontWeight.Black, -0.78),
    headlineSmall = interStyle(22, 27, FontWeight.SemiBold),
    titleLarge = interStyle(20, 25, FontWeight.Black, -0.6),
    titleMedium = interStyle(16, 20, FontWeight.Bold),
    titleSmall = interStyle(14, 18, FontWeight.SemiBold),
    bodyLarge = interStyle(16, 22, FontWeight.Normal),
    bodyMedium = interStyle(14, 20, FontWeight.Normal),
    bodySmall = interStyle(12, 16, FontWeight.Normal),
    labelLarge = interStyle(15, 20, FontWeight.Bold, 0.1),
    labelMedium = interStyle(12, 16, FontWeight.SemiBold),
    labelSmall = interStyle(11, 14, FontWeight.Bold, 0.2)
)
