package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
import com.revilla.labs.coinflow.core.designsystem.component.liquid.liquidMenuMotion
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
    val motion = liquidMenuMotion(isMenuExpanded = isMenuExpanded, actionCount = quickActions.size)

    Box(modifier = modifier.fillMaxSize()) {
        FloatingBar(
            tabs = tabs,
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        if (motion.isVisible) {
            MenuScrim(progress = motion.scrimProgress, onDismiss = onMenuToggle)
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
                menuButtonProgress = motion.menuButtonProgress,
                actionProgress = motion.actionProgress,
                isMenuVisible = motion.isVisible,
            )
            if (motion.isVisible) {
                quickActions.forEachIndexed { index, action ->
                    val progress = motion.actionProgress[index]
                    QuickActionButton(
                        action = action,
                        progress = progress,
                        contentAlpha = motion.actionContentAlpha[index],
                        offset = LiquidMotion.bubbleOffset(LiquidMotion.actionTarget(index, quickActions.size), progress),
                        onClick = { onQuickActionSelected(action.value) },
                    )
                }
            }
            MenuButton(
                isMenuExpanded = isMenuExpanded,
                menuProgress = motion.menuButtonProgress,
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
