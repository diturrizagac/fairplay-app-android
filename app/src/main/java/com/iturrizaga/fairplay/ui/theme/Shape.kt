package com.iturrizaga.fairplay.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object ConvocadosShapes {
    val IconBox = RoundedCornerShape(10.dp)
    val List = RoundedCornerShape(20.dp)
    val Tag = RoundedCornerShape(8.dp)
    val Input = RoundedCornerShape(18.dp)
    val Card = RoundedCornerShape(24.dp)
    val Sheet = RoundedCornerShape(28.dp)
    val Capsule = CircleShape
}

internal val MaterialShapes = Shapes(
    extraSmall = ConvocadosShapes.Tag,
    small = ConvocadosShapes.Tag,
    medium = ConvocadosShapes.Input,
    large = ConvocadosShapes.Card,
    extraLarge = ConvocadosShapes.Sheet
)

object ConvocadosSpacing {
    val Space1 = 4.dp
    val Space2 = 8.dp
    val Space3 = 12.dp
    val Space4 = 16.dp
    val Space5 = 22.dp
    val Space6 = 28.dp
    val IconBoxPadding = 10.dp
    val ChipVertical = 5.dp
    val XxxSmall = 2.dp
    val XxSmall = 4.dp
    val XSmall = 8.dp
    val Small = 12.dp
    val Medium = 16.dp
    val Large = 20.dp
    val XLarge = 24.dp
    val XxLarge = 32.dp
}
