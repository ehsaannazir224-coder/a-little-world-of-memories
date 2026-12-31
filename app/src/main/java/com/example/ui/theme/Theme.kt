package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LittleWorldColorScheme = darkColorScheme(
    primary = WarmGold,
    onPrimary = DeepNavy,
    primaryContainer = GlassSurfaceStrong,
    onPrimaryContainer = PaleGold,
    secondary = LavenderGlow,
    onSecondary = DeepNavy,
    secondaryContainer = TwilightBlue,
    onSecondaryContainer = LavenderSoft,
    tertiary = SoftPink,
    onTertiary = DeepNavy,
    tertiaryContainer = ColorTokens.TertiaryContainer,
    onTertiaryContainer = MoonlightText,
    background = DeepNavy,
    onBackground = MoonlightText,
    surface = MidnightIndigo,
    onSurface = MoonlightText,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = MistText,
    outline = GlassBorder,
    outlineVariant = GlassBorderGold,
    error = CoralMuted,
    onError = DeepNavy
)

private object ColorTokens {
    val TertiaryContainer = androidx.compose.ui.graphics.Color(0xFF33203E)
}

val LittleWorldShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun LittleWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LittleWorldColorScheme,
        typography = Typography,
        shapes = LittleWorldShapes,
        content = content
    )
}
