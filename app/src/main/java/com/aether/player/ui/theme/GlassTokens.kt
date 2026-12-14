package com.aether.player.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppTheme {
    MIDNIGHT_GLASS,
    AURORA_GLASS,
    FROSTED_LIGHT,
    EMERALD_GLASS,
    SUNSET_GLASS,
    CUSTOM_ACCENT
}

data class ThemePalette(
    val theme: AppTheme,
    val name: String,
    val backgroundBrush: Brush,
    val surfaceColor: Color,
    val surfaceVariantColor: Color,
    val borderColor: Color,
    val accentColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isLight: Boolean = false,
    val blurRadius: Dp = 16.dp,
    val cornerRadius: Dp = 16.dp
)

object GlassThemeTokens {
    fun getPalette(theme: AppTheme, customAccentHex: Int? = null): ThemePalette {
        val accent = customAccentHex?.let { Color(it) }

        return when (theme) {
            AppTheme.MIDNIGHT_GLASS -> ThemePalette(
                theme = AppTheme.MIDNIGHT_GLASS,
                name = "Midnight Glass",
                backgroundBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D0F14), Color(0xFF050608))
                ),
                surfaceColor = Color(0x26FFFFFF), // 15% white
                surfaceVariantColor = Color(0x1AFFFFFF),
                borderColor = Color(0x33FFFFFF),
                accentColor = accent ?: Color(0xFF517D78),
                textPrimary = Color(0xFFF8FAFC),
                textSecondary = Color(0xFF94A3B8)
            )

            AppTheme.AURORA_GLASS -> ThemePalette(
                theme = AppTheme.AURORA_GLASS,
                name = "Aurora Glass",
                backgroundBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF0284C7))
                ),
                surfaceColor = Color(0x330F172A),
                surfaceVariantColor = Color(0x2638BDF8),
                borderColor = Color(0x4038BDF8),
                accentColor = accent ?: Color(0xFF38BDF8),
                textPrimary = Color(0xFFF0F9FF),
                textSecondary = Color(0xFFBAE6FD)
            )

            AppTheme.FROSTED_LIGHT -> ThemePalette(
                theme = AppTheme.FROSTED_LIGHT,
                name = "Frosted Light",
                backgroundBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0))
                ),
                surfaceColor = Color(0xB3FFFFFF), // 70% white
                surfaceVariantColor = Color(0x80FFFFFF),
                borderColor = Color(0x33000000),
                accentColor = accent ?: Color(0xFF2563EB),
                textPrimary = Color(0xFF0F172A),
                textSecondary = Color(0xFF64748B),
                isLight = true
            )

            AppTheme.EMERALD_GLASS -> ThemePalette(
                theme = AppTheme.EMERALD_GLASS,
                name = "Emerald Glass",
                backgroundBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF064E3B), Color(0xFF022C22), Color(0xFF065F46))
                ),
                surfaceColor = Color(0x33047857),
                surfaceVariantColor = Color(0x2610B981),
                borderColor = Color(0x4034D399),
                accentColor = accent ?: Color(0xFF10B981),
                textPrimary = Color(0xFFECFDF5),
                textSecondary = Color(0xFFA7F3D0)
            )

            AppTheme.SUNSET_GLASS -> ThemePalette(
                theme = AppTheme.SUNSET_GLASS,
                name = "Sunset Glass",
                backgroundBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF4C1D95), Color(0xFF831843), Color(0xFF9A3412))
                ),
                surfaceColor = Color(0x33831843),
                surfaceVariantColor = Color(0x26F97316),
                borderColor = Color(0x40FB923C),
                accentColor = accent ?: Color(0xFFF97316),
                textPrimary = Color(0xFFFFF7ED),
                textSecondary = Color(0xFFFDBA74)
            )

            AppTheme.CUSTOM_ACCENT -> ThemePalette(
                theme = AppTheme.CUSTOM_ACCENT,
                name = "Custom Accent",
                backgroundBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF111827), Color(0xFF030712))
                ),
                surfaceColor = Color(0x26FFFFFF),
                surfaceVariantColor = Color(0x1AFFFFFF),
                borderColor = Color(0x33FFFFFF),
                accentColor = accent ?: Color(0xFFEC4899),
                textPrimary = Color(0xFFF9FAFB),
                textSecondary = Color(0xFF9CA3AF)
            )
        }
    }
}
