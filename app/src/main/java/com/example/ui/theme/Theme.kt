package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FlopFlipLightColors = lightColorScheme(
    primary = InkPrimary,
    onPrimary = Color.White,
    primaryContainer = SurfaceSubtle,
    onPrimaryContainer = InkPrimary,
    secondary = AccentOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = AccentEmerald,
    onTertiary = Color.White,
    tertiaryContainer = AccentEmeraldContainer,
    onTertiaryContainer = Color(0xFF065F46),
    background = SurfaceCanvas,
    onBackground = InkPrimary,
    surface = SurfaceCard,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = BorderLight,
    error = AccentRed,
    onError = Color.White
)

private val FlopFlipDarkColors = darkColorScheme(
    primary = Color(0xFFFAFAFA),
    onPrimary = InkPrimary,
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = AccentAmber,
    onSecondary = InkPrimary,
    secondaryContainer = Color(0xFF451A03),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = AccentEmerald,
    onTertiary = InkPrimary,
    background = ThemeNightBg,
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF27272A),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF3F3F46),
    onSurfaceVariant = Color(0xFFD4D4D8),
    outline = Color(0xFF52525B)
)

@Composable
fun FlopFlipTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) FlopFlipDarkColors else FlopFlipLightColors
    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        content = content
    )
}
