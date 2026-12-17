package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = KhataPrimaryDark,
    onPrimary = Color(0xFF0F172A),
    primaryContainer = KhataPrimaryContainerDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = KhataSecondary,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = KhataBackgroundDark,
    onBackground = KhataTextLight,
    surface = KhataSurfaceDark,
    onSurface = KhataTextLight,
    surfaceVariant = KhataSurfaceVariantDark,
    onSurfaceVariant = KhataTextMutedDark,
    outline = KhataOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = KhataPrimary,
    onPrimary = KhataOnPrimary,
    primaryContainer = KhataPrimaryContainer,
    onPrimaryContainer = KhataOnPrimaryContainer,
    secondary = KhataSecondary,
    onSecondary = KhataOnSecondary,
    secondaryContainer = KhataSecondaryContainer,
    onSecondaryContainer = KhataOnSecondaryContainer,
    background = KhataBackgroundLight,
    onBackground = KhataTextDark,
    surface = KhataSurfaceLight,
    onSurface = KhataTextDark,
    surfaceVariant = KhataSurfaceVariantLight,
    onSurfaceVariant = KhataTextMuted,
    outline = KhataOutlineLight
)

@Composable
fun CustomerKhataTheme(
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
