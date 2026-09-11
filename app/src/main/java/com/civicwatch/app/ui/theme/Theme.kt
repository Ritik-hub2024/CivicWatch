package com.civicwatch.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CivicTealLight,
    onPrimary = CivicBlueDark,
    primaryContainer = CivicBlueDark,
    onPrimaryContainer = CivicBlueContainer,
    secondary = CivicTealLight,
    onSecondary = CivicBlueDark,
    secondaryContainer = CivicTeal,
    onSecondaryContainer = CivicTealContainer,
    background = CivicOnSurface,
    onBackground = CivicSurface,
    surface = CivicOnSurface,
    onSurface = CivicSurface,
    surfaceVariant = CivicOnSurfaceVariant,
    onSurfaceVariant = CivicSurfaceVariant,
    outline = CivicOutline,
    error = CivicError,
    errorContainer = CivicErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = CivicBlue,
    onPrimary = CivicSurface,
    primaryContainer = CivicBlueContainer,
    onPrimaryContainer = CivicBlueDark,
    secondary = CivicTeal,
    onSecondary = CivicSurface,
    secondaryContainer = CivicTealContainer,
    onSecondaryContainer = CivicBlueDark,
    background = CivicSurface,
    onBackground = CivicOnSurface,
    surface = CivicSurface,
    onSurface = CivicOnSurface,
    surfaceVariant = CivicSurfaceVariant,
    onSurfaceVariant = CivicOnSurfaceVariant,
    outline = CivicOutline,
    error = CivicError,
    errorContainer = CivicErrorContainer
)

@Composable
fun CivicWatchTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CivicWatchTypography,
        shapes = CivicWatchShapes,
        content = content
    )
}
