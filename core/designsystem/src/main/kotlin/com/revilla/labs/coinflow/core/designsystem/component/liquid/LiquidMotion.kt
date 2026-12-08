package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

internal object LiquidMotion {
    const val MENU_ICON_ROTATION_DEGREES = 135f
    const val PRESSED_MENU_BUTTON_SCALE = 0.9f
    const val SCRIM_MAX_ALPHA = 0.5f

    const val BUBBLE_MOVE_MILLIS = 700
    const val CONTENT_FADE_MILLIS = 220
    const val MENU_BUTTON_MILLIS = 500
    const val SCRIM_FADE_MILLIS = 300
    const val TAB_SELECTION_MILLIS = 460
    const val TAB_POP_START_SCALE = 0.6f
    const val TAB_POP_START_ALPHA = 0.3f
    const val GOO_ALPHA_MULTIPLIER = 22f
    const val GOO_ALPHA_OFFSET = -10f * 255f

    private const val ACTION_STAGGER_MILLIS = 70
    private const val CONTENT_FADE_LAG_MILLIS = 200
    private const val COLLAPSED_BUBBLE_SCALE = 0.4f
    private const val GOO_STD_DEVIATION_DP = 9f
    private const val BLUR_SIGMA_PER_RADIUS = 0.57735f
    private const val BLUR_SIGMA_BIAS = 0.5f

    val LiquidEasing: Easing = CubicBezierEasing(0.68f, -0.4f, 0.27f, 1.4f)
    val CssEase: Easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    private val LeftSlot = DpOffset((-104).dp, (-62).dp)
    private val TopSlot = DpOffset(0.dp, (-122).dp)
    private val RightSlot = DpOffset(104.dp, (-62).dp)

    fun actionDelayMillis(index: Int, count: Int, isOpening: Boolean): Int {
        val order = if (isOpening) index else count - 1 - index
        return order * ACTION_STAGGER_MILLIS
    }

    fun contentFadeDelayMillis(index: Int, count: Int, isOpening: Boolean): Int =
        if (isOpening) actionDelayMillis(index, count, isOpening = true) + CONTENT_FADE_LAG_MILLIS else 0

    fun actionTarget(index: Int, count: Int): DpOffset = slotsFor(count)[index]

    fun bubbleOffset(target: DpOffset, progress: Float): DpOffset =
        DpOffset(
            x = target.x * progress,
            y = target.y * progress - LiquidBottomBarDimensions.BubbleCenterOffset,
        )

    fun bubbleScale(progress: Float): Float =
        COLLAPSED_BUBBLE_SCALE + (1f - COLLAPSED_BUBBLE_SCALE) * progress

    fun tabPopScale(progress: Float): Float =
        TAB_POP_START_SCALE + (1f - TAB_POP_START_SCALE) * progress

    fun tabPopAlpha(progress: Float): Float =
        (TAB_POP_START_ALPHA + (1f - TAB_POP_START_ALPHA) * progress).coerceIn(0f, 1f)

    fun gooBlurRadiusPx(density: Float): Float =
        (GOO_STD_DEVIATION_DP * density - BLUR_SIGMA_BIAS) / BLUR_SIGMA_PER_RADIUS

    private fun slotsFor(count: Int): List<DpOffset> = when (count) {
        1 -> listOf(TopSlot)
        2 -> listOf(LeftSlot, RightSlot)
        3 -> listOf(LeftSlot, TopSlot, RightSlot)
        else -> error("The liquid menu has room for one to three quick actions, not $count")
    }
}
