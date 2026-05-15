package com.kreeda.ankana.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val KreedaDarkColorScheme = darkColorScheme(
    primary = Green500,
    onPrimary = DarkBackground,
    primaryContainer = Green900,
    onPrimaryContainer = Green100,
    secondary = Blue500,
    onSecondary = DarkBackground,
    secondaryContainer = Blue900,
    onSecondaryContainer = Blue100,
    tertiary = Gold500,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = TextPrimary,
    outline = GlassBorder,
    outlineVariant = TextHint,
    inverseSurface = TextPrimary,
    inverseOnSurface = DarkBackground,
    inversePrimary = Green900
)

@Composable
fun KreedaAnkanaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KreedaDarkColorScheme,
        typography = KreedaTypography,
        content = content
    )
}
