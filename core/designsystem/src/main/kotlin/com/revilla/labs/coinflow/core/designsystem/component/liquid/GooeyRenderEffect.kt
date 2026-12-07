package com.revilla.labs.coinflow.core.designsystem.component.liquid

import android.graphics.ColorMatrixColorFilter
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect

private const val GOO_BLUR_RADIUS = 18f
private const val GOO_ALPHA_MULTIPLIER = 40f
private const val GOO_ALPHA_OFFSET = -4500f

internal fun gooeyRenderEffect(): RenderEffect? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) createGooeyRenderEffect() else null

@RequiresApi(Build.VERSION_CODES.S)
private fun createGooeyRenderEffect(): RenderEffect {
    val blur = android.graphics.RenderEffect.createBlurEffect(GOO_BLUR_RADIUS, GOO_BLUR_RADIUS, Shader.TileMode.DECAL)
    val alphaThreshold = android.graphics.RenderEffect.createColorFilterEffect(
        ColorMatrixColorFilter(
            floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, GOO_ALPHA_MULTIPLIER, GOO_ALPHA_OFFSET,
            ),
        ),
    )
    return android.graphics.RenderEffect.createChainEffect(alphaThreshold, blur).asComposeRenderEffect()
}
