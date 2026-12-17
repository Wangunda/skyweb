package com.beicode.skyweb.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SkywebDarkColorScheme = darkColorScheme(
    primary = SkywebPrimary,
    onPrimary = SkywebOnPrimary,
    secondary = SkywebAccent,
    onSecondary = SkywebOnPrimary,
    background = SkywebBackground,
    onBackground = SkywebText,
    surface = SkywebSurface,
    onSurface = SkywebText,
    surfaceVariant = SkywebSurface,
    onSurfaceVariant = SkywebMuted,
    outline = SkywebBorder,
)

@Composable
fun SkywebTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Skyweb is a dark-first brand: the same deep-red-on-near-black palette
    // is used regardless of system theme.
    MaterialTheme(
        colorScheme = SkywebDarkColorScheme,
        typography = SkywebTypography,
        content = content
    )
}
