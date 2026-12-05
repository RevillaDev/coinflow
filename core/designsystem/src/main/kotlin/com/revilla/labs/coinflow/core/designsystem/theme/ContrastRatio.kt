package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

private const val RED_WEIGHT = 0.2126
private const val GREEN_WEIGHT = 0.7152
private const val BLUE_WEIGHT = 0.0722
private const val LUMINANCE_OFFSET = 0.05
private const val LINEAR_THRESHOLD = 0.03928
private const val LINEAR_DIVISOR = 12.92
private const val GAMMA_OFFSET = 0.055
private const val GAMMA_DIVISOR = 1.055
private const val GAMMA_EXPONENT = 2.4

fun Color.contrastRatioAgainst(other: Color): Double {
    val ownLuminance = relativeLuminance()
    val otherLuminance = other.relativeLuminance()
    val lighter = max(ownLuminance, otherLuminance)
    val darker = min(ownLuminance, otherLuminance)
    return (lighter + LUMINANCE_OFFSET) / (darker + LUMINANCE_OFFSET)
}

private fun Color.relativeLuminance(): Double =
    RED_WEIGHT * red.linearized() + GREEN_WEIGHT * green.linearized() + BLUE_WEIGHT * blue.linearized()

private fun Float.linearized(): Double {
    val channel = toDouble()
    return if (channel <= LINEAR_THRESHOLD) {
        channel / LINEAR_DIVISOR
    } else {
        ((channel + GAMMA_OFFSET) / GAMMA_DIVISOR).pow(GAMMA_EXPONENT)
    }
}
