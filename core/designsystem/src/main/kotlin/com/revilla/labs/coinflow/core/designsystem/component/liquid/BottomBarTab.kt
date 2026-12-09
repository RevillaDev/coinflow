package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.BottomBarItem
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun <T> BottomBarTab(
    tab: BottomBarItem<T>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gradient = CoinflowTheme.extendedColors.brandGradient
    val selectionPop = remember { Animatable(if (isSelected) 1f else 0f) }
    LaunchedEffect(isSelected) {
        if (!isSelected) {
            selectionPop.snapTo(0f)
        } else if (selectionPop.value < 1f) {
            selectionPop.animateTo(
                targetValue = 1f,
                animationSpec = tween(LiquidMotion.TAB_SELECTION_MILLIS, easing = LiquidMotion.LiquidEasing),
            )
        }
    }

    Box(
        modifier = modifier
            .width(LiquidBottomBarDimensions.TabWidth)
            .height(LiquidBottomBarDimensions.TabHeight)
            .graphicsLayer {
                if (isSelected) {
                    val scale = LiquidMotion.tabPopScale(selectionPop.value)
                    scaleX = scale
                    scaleY = scale
                    alpha = LiquidMotion.tabPopAlpha(selectionPop.value)
                }
            }
            .clip(LiquidBottomBarDimensions.TabShape)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(listOf(gradient.start, gradient.end)),
                        LiquidBottomBarDimensions.TabShape,
                    ),
            )
        }
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun BottomBarTabPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            BottomBarTab(
                tab = PreviewBottomBarItems.tabs.first(),
                isSelected = true,
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
