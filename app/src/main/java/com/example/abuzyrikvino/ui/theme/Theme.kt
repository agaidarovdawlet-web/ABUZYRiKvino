package com.example.abuzyrikvino.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = WinePinkLight,
    onPrimary = Color(0xFF3D001E),
    secondary = WinePinkLight,
    tertiary = Color(0xFF81C784),
    background = Color(0xFF0F1710),
    onBackground = Color(0xFFE6F2E4),
    surface = Color(0xFF172218),
    onSurface = Color(0xFFE9F2E8),
    surfaceVariant = Color(0xFF243225),
    onSurfaceVariant = Color(0xFFC7D6C6),
    primaryContainer = Color(0xFF285B2C),
    onPrimaryContainer = Color(0xFFE2F4DD),
    secondaryContainer = Color(0xFF73304C),
    onSecondaryContainer = Color(0xFFFFD9E4)
)

private val LightColorScheme = lightColorScheme(
    primary = WineGreen,
    secondary = WinePink,
    tertiary = WinePinkLight,
    background = Color(0xFFF8FCF4),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = WineGreenDark,
    onSurface = WineText,
    surfaceVariant = Color(0xFFE4EEDC),
    onSurfaceVariant = Color(0xFF566052),
    primaryContainer = Color(0xFFD8F0D4),
    onPrimaryContainer = WineGreenDark,
    secondaryContainer = Color(0xFFFFD9E4),
    onSecondaryContainer = Color(0xFF5F0B2C)
)

@Composable
fun ABUZYRiKvinoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
