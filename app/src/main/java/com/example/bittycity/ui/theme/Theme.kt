package com.example.bittycity.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BittyCityColorScheme = lightColorScheme(
    primary = HeroCobalt,
    onPrimary = Color.White,
    primaryContainer = HeroSkyLight,
    onPrimaryContainer = HeroCobalt,
    secondary = CapeCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4E6),
    onSecondaryContainer = CapeCrimsonDark,
    tertiary = StarlightGold,
    onTertiary = InkPlum,
    tertiaryContainer = Color(0xFFFFF3C4),
    onTertiaryContainer = InkPlum,
    background = PaperCream,
    onBackground = InkPlum,
    surface = PaperCard,
    onSurface = InkPlum,
    surfaceVariant = PaperWarm,
    onSurfaceVariant = InkPlumSoft,
    outline = OutlineSand,
    outlineVariant = InkPlum
)

val BittyCityShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun BittyCityTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BittyCityColorScheme,
        typography = BittyCityTypography,
        shapes = BittyCityShapes,
        content = content
    )
}
