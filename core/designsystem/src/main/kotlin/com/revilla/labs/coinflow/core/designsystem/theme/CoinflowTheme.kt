package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalCoinflowExtendedColors = staticCompositionLocalOf { LightExtendedColors }

@Composable
fun CoinflowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = themeColorsFor(isDarkTheme = darkTheme)
    CompositionLocalProvider(LocalCoinflowExtendedColors provides colors.extended) {
        MaterialTheme(
            colorScheme = colors.scheme,
            typography = CoinflowTypography,
            content = content,
        )
    }
}

object CoinflowTheme {

    val extendedColors: CoinflowExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCoinflowExtendedColors.current
}
