package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomBarItem<T>(
    val value: T,
    val label: String,
    val icon: ImageVector,
)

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
}
