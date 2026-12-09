package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class LiquidMotionTest {

    @Test
    fun `the motion uses the design timings`() {
        assertEquals(700, LiquidMotion.BUBBLE_MOVE_MILLIS)
        assertEquals(220, LiquidMotion.CONTENT_FADE_MILLIS)
        assertEquals(500, LiquidMotion.MENU_BUTTON_MILLIS)
        assertEquals(300, LiquidMotion.SCRIM_FADE_MILLIS)
        assertEquals(460, LiquidMotion.TAB_SELECTION_MILLIS)
    }

    @Test
    fun `a newly selected tab pops in from the design start values`() {
        assertEquals(0.6f, LiquidMotion.TAB_POP_START_SCALE, PRECISION)
        assertEquals(0.3f, LiquidMotion.TAB_POP_START_ALPHA, PRECISION)
    }

    @Test
    fun `opening moves each quick action 70 ms after the previous one`() {
        assertEquals(listOf(0, 70, 140), (0..2).map { index -> LiquidMotion.actionDelayMillis(index, 3, isOpening = true) })
    }

    @Test
    fun `closing moves the quick actions back in reverse order`() {
        assertEquals(listOf(140, 70, 0), (0..2).map { index -> LiquidMotion.actionDelayMillis(index, 3, isOpening = false) })
    }

    @Test
    fun `quick action content fades in 200 ms after its bubble starts moving`() {
        assertEquals(listOf(200, 270), (0..1).map { index -> LiquidMotion.contentFadeDelayMillis(index, 2, isOpening = true) })
    }

    @Test
    fun `quick action content fades out at once when closing`() {
        assertEquals(listOf(0, 0), (0..1).map { index -> LiquidMotion.contentFadeDelayMillis(index, 2, isOpening = false) })
    }

    @Test
    fun `two quick actions take the left and right design slots`() {
        assertEquals(
            listOf(DpOffset((-104).dp, (-62).dp), DpOffset(104.dp, (-62).dp)),
            (0..1).map { index -> LiquidMotion.actionTarget(index, 2) },
        )
    }

    @Test
    fun `three quick actions also take the top design slot`() {
        assertEquals(
            listOf(DpOffset((-104).dp, (-62).dp), DpOffset(0.dp, (-122).dp), DpOffset(104.dp, (-62).dp)),
            (0..2).map { index -> LiquidMotion.actionTarget(index, 3) },
        )
    }

    @Test
    fun `the liquid easing backs off at the start and overshoots at the end`() {
        assertEquals(0f, LiquidMotion.LiquidEasing.transform(0f), PRECISION)
        assertEquals(-0.0459f, LiquidMotion.LiquidEasing.transform(0.1f), CURVE_PRECISION)
        assertEquals(0.5873f, LiquidMotion.LiquidEasing.transform(0.5f), CURVE_PRECISION)
        assertEquals(1.0437f, LiquidMotion.LiquidEasing.transform(0.9f), CURVE_PRECISION)
        assertEquals(1f, LiquidMotion.LiquidEasing.transform(1f), PRECISION)
    }

    @Test
    fun `fades use the CSS ease curve`() {
        assertEquals(0.4085f, LiquidMotion.CssEase.transform(0.25f), CURVE_PRECISION)
        assertEquals(0.8024f, LiquidMotion.CssEase.transform(0.5f), CURVE_PRECISION)
    }

    @Test
    fun `the goo blur matches the design blur at any density`() {
        assertEquals(14.722f, LiquidMotion.gooBlurRadiusPx(density = 1f), CURVE_PRECISION)
        assertEquals(45.899f, LiquidMotion.gooBlurRadiusPx(density = 3f), CURVE_PRECISION)
    }

    @Test
    fun `the goo edge matches the design filter`() {
        assertEquals(22f, LiquidMotion.GOO_ALPHA_MULTIPLIER, PRECISION)
        assertEquals(-2550f, LiquidMotion.GOO_ALPHA_OFFSET, PRECISION)
    }

    private companion object {
        const val PRECISION = 0.0001f
        const val CURVE_PRECISION = 0.002f
    }
}
