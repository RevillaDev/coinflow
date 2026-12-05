package com.revilla.labs.coinflow.core.designsystem.theme

import org.junit.Assert.assertSame
import org.junit.Test

class CoinflowThemeColorsTest {

    @Test
    fun `the light theme uses the light tokens`() {
        val colors = themeColorsFor(isDarkTheme = false)

        assertSame(LightColorScheme, colors.scheme)
        assertSame(LightExtendedColors, colors.extended)
    }

    @Test
    fun `the dark theme uses the dark tokens`() {
        val colors = themeColorsFor(isDarkTheme = true)

        assertSame(DarkColorScheme, colors.scheme)
        assertSame(DarkExtendedColors, colors.extended)
    }
}
