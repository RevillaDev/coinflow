package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun BoxScope.LiquidLayer(
    menuButtonProgress: Float,
    actionProgress: List<Float>,
    isMenuVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val gooeyEffect = remember(density) { gooeyRenderEffect(density) }

    Box(modifier = modifier.matchParentSize()) {
        LiquidShapes(
            menuButtonProgress = menuButtonProgress,
            actionProgress = actionProgress,
            isMenuVisible = isMenuVisible,
            modifier = Modifier.graphicsLayer { renderEffect = gooeyEffect },
        )
        LiquidShapes(
            menuButtonProgress = menuButtonProgress,
            actionProgress = actionProgress,
            isMenuVisible = isMenuVisible,
        )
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
            LiquidLayer(menuButtonProgress = 1f, actionProgress = listOf(1f, 1f), isMenuVisible = true)
        }
    }
}
