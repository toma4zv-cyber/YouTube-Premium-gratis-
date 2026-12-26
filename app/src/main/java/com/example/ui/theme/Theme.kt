package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = CoralContainerDark,
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = AmberSecondary,
    onSecondary = Color(0xFF281800),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = Color(0xFFFFE5B8),
    tertiary = SlateTertiary,
    onTertiary = Color(0xFF061E3D),
    tertiaryContainer = SlateContainerDark,
    onTertiaryContainer = Color(0xFFD6E6FF),
    background = ObsidianBg,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = ObsidianTextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = CoralContainerLight,
    onPrimaryContainer = Color(0xFF400011),
    secondary = Color(0xFFC27800),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = Color(0xFF331D00),
    tertiary = Color(0xFF2962CC),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = SlateContainerLight,
    onTertiaryContainer = Color(0xFF001C47),
    background = DaylightBg,
    onBackground = DaylightTextPrimary,
    surface = DaylightSurface,
    onSurface = DaylightTextPrimary,
    surfaceVariant = DaylightSurfaceContainer,
    onSurfaceVariant = DaylightTextSecondary,
    surfaceContainerLowest = DaylightSurface,
    surfaceContainerLow = DaylightBg,
    surfaceContainer = DaylightSurfaceContainer,
    surfaceContainerHigh = DaylightSurfaceHigh,
    surfaceContainerHighest = DaylightSurfaceHighest,
    outline = DaylightOutline,
    outlineVariant = DaylightOutlineVariant
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VideoExtraTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
