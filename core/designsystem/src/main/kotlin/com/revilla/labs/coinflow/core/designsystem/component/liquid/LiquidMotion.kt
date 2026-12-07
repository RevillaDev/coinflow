package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.ui.unit.DpOffset
import kotlin.math.cos
import kotlin.math.sin

internal object LiquidMotion {
    const val MENU_DAMPING_RATIO = 0.6f
    const val MENU_ICON_ROTATION_DEGREES = 135f
    const val PRESSED_MENU_BUTTON_SCALE = 0.9f
    const val SCRIM_MAX_ALPHA = 0.5f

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
}
