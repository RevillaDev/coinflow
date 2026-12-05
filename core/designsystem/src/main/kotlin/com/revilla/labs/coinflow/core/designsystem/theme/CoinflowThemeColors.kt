package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.material3.ColorScheme

internal data class CoinflowThemeColors(
    val scheme: ColorScheme,
    val extended: CoinflowExtendedColors,
)

internal fun themeColorsFor(isDarkTheme: Boolean): CoinflowThemeColors =
    if (isDarkTheme) {
        CoinflowThemeColors(scheme = DarkColorScheme, extended = DarkExtendedColors)
    } else {
        CoinflowThemeColors(scheme = LightColorScheme, extended = LightExtendedColors)
    }
