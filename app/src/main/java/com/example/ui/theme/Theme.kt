package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class LedgerExtendedColors(
    val isDark: Boolean,
    val positive: Color,
    val positiveBadgeBg: Color,
    val positiveContainer: Color,
    val positiveOnContainer: Color,
    val negative: Color,
    val negativeBadgeBg: Color,
    val negativeContainer: Color,
    val negativeOnContainer: Color,
    val settledBadgeBg: Color,
    val settledText: Color,
    val navBarContainer: Color,
    val kofiAccent: Color,
    val kofiOnAccent: Color
)

private val LightExtendedColors = LedgerExtendedColors(
    isDark = false,
    positive = MinimalPositive,
    positiveBadgeBg = MinimalPositiveBadgeBg,
    positiveContainer = MinimalPositiveContainer,
    positiveOnContainer = MinimalPositiveOnContainer,
    negative = MinimalNegative,
    negativeBadgeBg = MinimalNegativeBadgeBg,
    negativeContainer = MinimalNegativeContainer,
    negativeOnContainer = MinimalNegativeOnContainer,
    settledBadgeBg = MinimalSettledBadgeBg,
    settledText = MinimalSettledText,
    navBarContainer = MinimalNavBarBgLight,
    kofiAccent = KofiAccent,
    kofiOnAccent = KofiOnAccent
)

private val DarkExtendedColors = LedgerExtendedColors(
    isDark = true,
    positive = MinimalPositiveDark,
    positiveBadgeBg = MinimalPositiveBadgeBg,
    positiveContainer = DarkPositiveContainer,
    positiveOnContainer = DarkPositiveOnContainer,
    negative = MinimalNegativeDark,
    negativeBadgeBg = MinimalNegativeBadgeBg,
    negativeContainer = DarkNegativeContainer,
    negativeOnContainer = DarkNegativeOnContainer,
    settledBadgeBg = MinimalSettledBadgeBg,
    settledText = DarkOnSurfaceVariant,
    navBarContainer = DarkNavBarBg,
    kofiAccent = KofiAccent,
    kofiOnAccent = KofiOnAccent
)

val LocalLedgerColors = staticCompositionLocalOf { LightExtendedColors }

object LedgerTheme {
    val colors: LedgerExtendedColors
        @Composable
        get() = LocalLedgerColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkOnSecondaryContainer,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outlineVariant = DarkOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = MinimalBluePrimary,
    onPrimary = MinimalBlueOnPrimary,
    primaryContainer = MinimalBlueContainer,
    onPrimaryContainer = MinimalBlueOnContainer,
    secondary = MinimalNeutralOnContainer,
    onSecondary = MinimalSurface,
    secondaryContainer = MinimalNeutralContainer,
    onSecondaryContainer = MinimalNeutralOnContainer,
    background = MinimalBackground,
    onBackground = MinimalOnBackground,
    surface = MinimalSurface,
    onSurface = MinimalOnSurface,
    surfaceVariant = MinimalSurfaceVariant,
    onSurfaceVariant = MinimalOnSurfaceVariant,
    outlineVariant = MinimalOutlineVariant,
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Light theme is default
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalLedgerColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun resolveIsDarkTheme(mode: String): Boolean {
    return when (mode) {
        "DARK" -> true
        "SYSTEM" -> isSystemInDarkTheme()
        else -> false // LIGHT is default
    }
}
