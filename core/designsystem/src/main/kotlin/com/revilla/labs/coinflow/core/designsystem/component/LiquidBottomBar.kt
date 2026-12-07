package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.liquid.FloatingBar
import com.revilla.labs.coinflow.core.designsystem.component.liquid.LiquidBottomBarDimensions
import com.revilla.labs.coinflow.core.designsystem.component.liquid.LiquidLayer
import com.revilla.labs.coinflow.core.designsystem.component.liquid.LiquidMotion
import com.revilla.labs.coinflow.core.designsystem.component.liquid.MenuButton
import com.revilla.labs.coinflow.core.designsystem.component.liquid.MenuScrim
import com.revilla.labs.coinflow.core.designsystem.component.liquid.PreviewBottomBarItems
import com.revilla.labs.coinflow.core.designsystem.component.liquid.QuickActionButton
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
fun <T, A> LiquidBottomBar(
    tabs: List<BottomBarItem<T>>,
    selectedTab: T?,
    onTabSelected: (T) -> Unit,
    quickActions: List<BottomBarItem<A>>,
    isMenuExpanded: Boolean,
    onMenuToggle: () -> Unit,
    onQuickActionSelected: (A) -> Unit,
    expandMenuLabel: String,
    collapseMenuLabel: String,
    modifier: Modifier = Modifier,
) {
    val menuProgress by animateFloatAsState(
        targetValue = if (isMenuExpanded) 1f else 0f,
        animationSpec = spring(dampingRatio = LiquidMotion.MENU_DAMPING_RATIO, stiffness = Spring.StiffnessLow),
        label = "liquidMenuProgress",
    )
    val isMenuVisible = isMenuExpanded || menuProgress > 0f

    Box(modifier = modifier.fillMaxSize()) {
        FloatingBar(
            tabs = tabs,
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        if (isMenuVisible) {
            MenuScrim(progress = menuProgress, onDismiss = onMenuToggle)
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = LiquidBottomBarDimensions.MenuButtonBottomPadding)
                .width(LiquidBottomBarDimensions.MenuAreaWidth)
                .height(LiquidBottomBarDimensions.MenuAreaHeight),
        ) {
            LiquidLayer(
                actionCount = quickActions.size,
                menuProgress = menuProgress,
                isMenuVisible = isMenuVisible,
            )
            if (isMenuVisible) {
                quickActions.forEachIndexed { index, action ->
                    val actionProgress = LiquidMotion.staggeredProgress(menuProgress, index)
                    QuickActionButton(
                        action = action,
                        progress = actionProgress,
                        offset = LiquidMotion.bubbleOffset(index, quickActions.size, actionProgress),
                        onClick = { onQuickActionSelected(action.value) },
                    )
                }
            }
            MenuButton(
                isMenuExpanded = isMenuExpanded,
                menuProgress = menuProgress,
                expandMenuLabel = expandMenuLabel,
                collapseMenuLabel = collapseMenuLabel,
                onClick = onMenuToggle,
            )
        }
    }
}

private class MenuExpandedProvider : PreviewParameterProvider<Boolean> {
    override val values = sequenceOf(false, true)
}

@PreviewLightDark
@Composable
private fun LiquidBottomBarPreview(@PreviewParameter(MenuExpandedProvider::class) isMenuExpanded: Boolean) {
    CoinflowTheme {
        Box(
            modifier = Modifier
                .width(400.dp)
                .height(520.dp)
                .background(MaterialTheme.colorScheme.background),
        ) {
            LiquidBottomBar(
                tabs = PreviewBottomBarItems.tabs,
                selectedTab = 0,
                onTabSelected = {},
                quickActions = PreviewBottomBarItems.quickActions,
                isMenuExpanded = isMenuExpanded,
                onMenuToggle = {},
                onQuickActionSelected = {},
                expandMenuLabel = "Abrir accesos rápidos",
                collapseMenuLabel = "Cerrar accesos rápidos",
            )
        }
    }
}
