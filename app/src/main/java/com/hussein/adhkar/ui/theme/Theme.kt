package com.hussein.adhkar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.hussein.adhkar.data.ThemeMode

data class ExtendedColors(
    val cardBorder: Color,
    val completedCardBackground: Color,
    val completedCardBorder: Color,
    val textMuted: Color,
    val pillBackground: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        cardBorder = LightBorder,
        completedCardBackground = LightCompletedCard,
        completedCardBorder = LightCompletedBorder,
        textMuted = LightTextMuted,
        pillBackground = LightSurfaceVariant
    )
}

private val LightColors = lightColorScheme(
    primary = LightAccent,
    onPrimary = Color.White,
    primaryContainer = LightAccentContainer,
    onPrimaryContainer = LightAccent,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder
)

private val DarkColors = darkColorScheme(
    primary = DarkAccent,
    onPrimary = Color(0xFF0E241B),
    primaryContainer = DarkAccentContainer,
    onPrimaryContainer = DarkAccent,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder
)

@Composable
fun AdhkarAppTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColors else LightColors
    val extendedColors = if (isDark) {
        ExtendedColors(
            cardBorder = DarkBorder,
            completedCardBackground = DarkCompletedCard,
            completedCardBorder = DarkCompletedBorder,
            textMuted = DarkTextMuted,
            pillBackground = DarkSurfaceVariant
        )
    } else {
        ExtendedColors(
            cardBorder = LightBorder,
            completedCardBackground = LightCompletedCard,
            completedCardBorder = LightCompletedBorder,
            textMuted = LightTextMuted,
            pillBackground = LightSurfaceVariant
        )
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
