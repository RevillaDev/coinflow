package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.getValue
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
    val selectionProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bottomBarTabSelection",
    )

    Box(
        modifier = modifier
            .width(LiquidBottomBarDimensions.TabWidth)
            .height(LiquidBottomBarDimensions.TabHeight)
            .clip(LiquidBottomBarDimensions.TabShape)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = selectionProgress
                    scaleY = selectionProgress
                    alpha = selectionProgress.coerceIn(0f, 1f)
                }
                .background(
                    Brush.linearGradient(listOf(gradient.start, gradient.end)),
                    LiquidBottomBarDimensions.TabShape,
                ),
        )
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
