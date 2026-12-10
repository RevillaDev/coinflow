package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class CoinflowTypographyTest {

    @Test
    fun `large amounts use the display font at 38 sp semibold`() {
        assertStyle(CoinflowTypography.displaySmall, DisplayFontFamily, 38.sp, FontWeight.SemiBold)
    }

    @Test
    fun `large amounts use tabular figures so digits align`() {
        assertEquals("tnum", CoinflowTypography.displaySmall.fontFeatureSettings)
    }

    @Test
    fun `screen titles use the display font at 24 sp semibold`() {
        assertStyle(CoinflowTypography.headlineSmall, DisplayFontFamily, 24.sp, FontWeight.SemiBold)
    }

    @Test
    fun `section headers use the body font at 15 sp semibold`() {
        assertStyle(CoinflowTypography.titleSmall, BodyFontFamily, 15.sp, FontWeight.SemiBold)
    }

    @Test
    fun `body text uses the body font at 14 sp regular`() {
        assertStyle(CoinflowTypography.bodyMedium, BodyFontFamily, 14.sp, FontWeight.Normal)
    }

    @Test
    fun `secondary text uses the body font at 13 sp regular`() {
        assertStyle(CoinflowTypography.bodySmall, BodyFontFamily, 13.sp, FontWeight.Normal)
    }

    @Test
    fun `secondary labels use the body font at 12 sp regular`() {
        assertStyle(CoinflowTypography.labelMedium, BodyFontFamily, 12.sp, FontWeight.Normal)
    }

    @Test
    fun `chart labels use the body font at 11 sp medium`() {
        assertStyle(CoinflowTypography.labelSmall, BodyFontFamily, 11.sp, FontWeight.Medium)
    }

    private fun assertStyle(style: TextStyle, family: FontFamily, size: TextUnit, weight: FontWeight) {
        assertEquals(family, style.fontFamily)
        assertEquals(size, style.fontSize)
        assertEquals(weight, style.fontWeight)
    }
}
