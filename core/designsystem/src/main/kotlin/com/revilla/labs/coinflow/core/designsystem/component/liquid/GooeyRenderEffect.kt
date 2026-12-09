package com.revilla.labs.coinflow.core.designsystem.component.liquid

import android.graphics.ColorMatrixColorFilter
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect

internal fun gooeyRenderEffect(density: Float): RenderEffect? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) createGooeyRenderEffect(density) else null

@RequiresApi(Build.VERSION_CODES.S)
private fun createGooeyRenderEffect(density: Float): RenderEffect {
    val blurRadius = LiquidMotion.gooBlurRadiusPx(density)
    val blur = android.graphics.RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.DECAL)
    val alphaThreshold = android.graphics.RenderEffect.createColorFilterEffect(
        ColorMatrixColorFilter(
            floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, LiquidMotion.GOO_ALPHA_MULTIPLIER, LiquidMotion.GOO_ALPHA_OFFSET,
            ),
        ),
    )
    return android.graphics.RenderEffect.createChainEffect(alphaThreshold, blur).asComposeRenderEffect()
}
