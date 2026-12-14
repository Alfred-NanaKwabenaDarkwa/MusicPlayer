package com.aether.player.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalThemePalette = staticCompositionLocalOf {
    GlassThemeTokens.getPalette(AppTheme.MIDNIGHT_GLASS)
}

// Backwards compatibility colors
val SystemSurface = Color(0xFF000000)
val AccentColor = Color(0xFF517D78)
val LiquidGlassSheet = Color(0x26FFFFFF)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

@Composable
fun AetherPlayerTheme(
    appTheme: AppTheme = AppTheme.MIDNIGHT_GLASS,
    customAccentHex: Int? = null,
    content: @Composable () -> Unit
) {
    val palette = GlassThemeTokens.getPalette(appTheme, customAccentHex)

    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            background = Color.Transparent,
            surface = palette.surfaceColor,
            primary = palette.accentColor,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary
        )
    } else {
        darkColorScheme(
            background = Color.Transparent,
            surface = palette.surfaceColor,
            primary = palette.accentColor,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary
        )
    }

    CompositionLocalProvider(LocalThemePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
