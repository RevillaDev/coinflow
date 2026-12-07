package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun BoxScope.LiquidLayer(
    actionCount: Int,
    menuProgress: Float,
    isMenuVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val gradient = CoinflowTheme.extendedColors.brandGradient
    val brush = Brush.linearGradient(listOf(gradient.start, gradient.end))
    val gooeyEffect = remember { gooeyRenderEffect() }

    Box(
        modifier = modifier
            .matchParentSize()
            .graphicsLayer { renderEffect = gooeyEffect },
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(LiquidBottomBarDimensions.MenuButtonSize)
                .graphicsLayer {
                    val pressedScale = 1f - (1f - LiquidMotion.PRESSED_MENU_BUTTON_SCALE) * menuProgress.coerceIn(0f, 1f)
                    scaleX = pressedScale
                    scaleY = pressedScale
                }
                .background(brush, CircleShape),
        )
        if (isMenuVisible) {
            repeat(actionCount) { index ->
                val actionProgress = LiquidMotion.staggeredProgress(menuProgress, index)
                val offset = LiquidMotion.bubbleOffset(index, actionCount, actionProgress)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset { IntOffset(offset.x.roundToPx(), offset.y.roundToPx()) }
                        .size(LiquidBottomBarDimensions.QuickActionSize)
                        .graphicsLayer {
                            val scale = LiquidMotion.bubbleScale(actionProgress)
                            scaleX = scale
                            scaleY = scale
                        }
                        .background(brush, CircleShape),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LiquidLayerPreview() {
    CoinflowTheme {
        Box(
            modifier = Modifier
                .size(LiquidBottomBarDimensions.MenuAreaWidth, LiquidBottomBarDimensions.MenuAreaHeight)
                .background(MaterialTheme.colorScheme.background),
        ) {
            LiquidLayer(actionCount = 2, menuProgress = 1f, isMenuVisible = true)
        }
    }
}
