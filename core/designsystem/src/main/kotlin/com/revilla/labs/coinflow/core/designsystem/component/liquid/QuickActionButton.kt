package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.BottomBarItem
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun <A> BoxScope.QuickActionButton(
    action: BottomBarItem<A>,
    progress: Float,
    contentAlpha: Float,
    offset: DpOffset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .align(Alignment.BottomCenter)
            .offset { IntOffset(offset.x.roundToPx(), offset.y.roundToPx()) }
            .graphicsLayer {
                val scale = LiquidMotion.bubbleScale(progress)
                val bubbleCenterFromTop = size.height - (LiquidBottomBarDimensions.QuickActionSize / 2).toPx()
                scaleX = scale
                scaleY = scale
                alpha = contentAlpha
                transformOrigin = TransformOrigin(0.5f, if (size.height > 0f) bubbleCenterFromTop / size.height else 1f)
            }
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LiquidBottomBarDimensions.LabelGap),
    ) {
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.inverseOnSurface,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.inverseSurface, LiquidBottomBarDimensions.LabelShape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
        Box(
            modifier = Modifier.size(LiquidBottomBarDimensions.QuickActionSize),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(LiquidBottomBarDimensions.QuickActionIconSize),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun QuickActionButtonPreview() {
    CoinflowTheme {
        val gradient = CoinflowTheme.extendedColors.brandGradient
        Box(
            modifier = Modifier
                .size(160.dp)
                .background(MaterialTheme.colorScheme.background),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(LiquidBottomBarDimensions.QuickActionSize)
                    .background(Brush.linearGradient(listOf(gradient.start, gradient.end)), CircleShape),
            )
            QuickActionButton(
                action = PreviewBottomBarItems.quickActions.first(),
                progress = 1f,
                contentAlpha = 1f,
                offset = DpOffset.Zero,
                onClick = {},
            )
        }
    }
}
