package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KathaDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4C0D1E),
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = PremiumPurple,
    onSecondary = Color.White,
    secondaryContainer = PremiumPurpleDark,
    onSecondaryContainer = Color(0xFFE7DEFF),
    tertiary = CoinGold,
    onTertiary = Color(0xFF1F1600),
    tertiaryContainer = Color(0xFF3E2D05),
    onTertiaryContainer = Color(0xFFFFE7AE),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CinemaSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHigh = CardSurfaceHigh,
    outline = SubtleBorder,
    outlineVariant = Color(0xFF232333)
)

val KathaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KathaFMTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KathaDarkColorScheme,
        typography = KathaTypography,
        shapes = KathaShapes,
        content = content
    )
}
