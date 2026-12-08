package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.unit.DpOffset
import kotlin.math.cos
import kotlin.math.sin

internal object LiquidMotion {
    const val MENU_DAMPING_RATIO = 0.6f
    const val MENU_ICON_ROTATION_DEGREES = 135f
    const val PRESSED_MENU_BUTTON_SCALE = 0.9f
    const val SCRIM_MAX_ALPHA = 0.5f

    const val BUBBLE_MOVE_MILLIS = 0
    const val CONTENT_FADE_MILLIS = 0
    const val MENU_BUTTON_MILLIS = 0
    const val SCRIM_FADE_MILLIS = 0
    const val TAB_SELECTION_MILLIS = 0
    const val TAB_POP_START_SCALE = 0f
    const val TAB_POP_START_ALPHA = 0f
    const val GOO_ALPHA_MULTIPLIER = 0f
    const val GOO_ALPHA_OFFSET = 0f

    val LiquidEasing: Easing = LinearEasing
    val CssEase: Easing = LinearEasing

    private const val FIRST_ACTION_ANGLE_DEGREES = 225.0
    private const val LAST_ACTION_ANGLE_DEGREES = 315.0
    private const val SINGLE_ACTION_ANGLE_DEGREES = 270.0
    private const val ACTION_STAGGER = 0.12f
    private const val COLLAPSED_BUBBLE_SCALE = 0.4f

    fun staggeredProgress(menuProgress: Float, index: Int): Float {
        val start = index * ACTION_STAGGER
        return ((menuProgress - start) / (1f - start)).coerceAtLeast(0f)
    }

    fun bubbleScale(progress: Float): Float =
        COLLAPSED_BUBBLE_SCALE + (1f - COLLAPSED_BUBBLE_SCALE) * progress

    fun bubbleOffset(index: Int, count: Int, progress: Float): DpOffset {
        val angleDegrees = if (count == 1) {
            SINGLE_ACTION_ANGLE_DEGREES
        } else {
            FIRST_ACTION_ANGLE_DEGREES + (LAST_ACTION_ANGLE_DEGREES - FIRST_ACTION_ANGLE_DEGREES) * index / (count - 1)
        }
        val angleRadians = Math.toRadians(angleDegrees)
        return DpOffset(
            x = LiquidBottomBarDimensions.QuickActionRadius * (cos(angleRadians) * progress).toFloat(),
            y = LiquidBottomBarDimensions.QuickActionRadius * (sin(angleRadians) * progress).toFloat() -
                LiquidBottomBarDimensions.BubbleCenterOffset,
        )
    }

    fun actionDelayMillis(index: Int, count: Int, isOpening: Boolean): Int = 0

    fun contentFadeDelayMillis(index: Int, count: Int, isOpening: Boolean): Int = 0

    fun actionTarget(index: Int, count: Int): DpOffset = DpOffset.Zero

    fun gooBlurRadiusPx(density: Float): Float = 0f
}
