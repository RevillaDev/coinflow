package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun BoxScope.LiquidShapes(
    menuButtonProgress: Float,
    actionProgress: List<Float>,
    isMenuVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val gradient = CoinflowTheme.extendedColors.brandGradient
    val brush = Brush.linearGradient(listOf(gradient.start, gradient.end))

    Box(modifier = modifier.matchParentSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(LiquidBottomBarDimensions.MenuButtonSize)
                .graphicsLayer {
                    val pressedScale = 1f - (1f - LiquidMotion.PRESSED_MENU_BUTTON_SCALE) * menuButtonProgress
                    scaleX = pressedScale
                    scaleY = pressedScale
                }
                .background(brush, CircleShape),
        )
        if (isMenuVisible) {
            actionProgress.forEachIndexed { index, progress ->
                val target = LiquidMotion.actionTarget(index, actionProgress.size)
                val offset = LiquidMotion.bubbleOffset(target, progress)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset { IntOffset(offset.x.roundToPx(), offset.y.roundToPx()) }
                        .size(LiquidBottomBarDimensions.QuickActionSize)
                        .graphicsLayer {
                            val scale = LiquidMotion.bubbleScale(progress)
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
private fun LiquidShapesPreview() {
    CoinflowTheme {
        Box(
            modifier = Modifier
                .size(LiquidBottomBarDimensions.MenuAreaWidth, LiquidBottomBarDimensions.MenuAreaHeight)
                .background(MaterialTheme.colorScheme.background),
        ) {
            LiquidShapes(menuButtonProgress = 0.5f, actionProgress = listOf(0.5f, 0.5f), isMenuVisible = true)
        }
    }
}
