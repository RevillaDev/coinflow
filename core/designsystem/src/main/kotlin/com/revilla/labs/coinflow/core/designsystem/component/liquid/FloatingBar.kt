package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.BottomBarItem
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun <T> FloatingBar(
    tabs: List<BottomBarItem<T>>,
    selectedTab: T?,
    onTabSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val leadingTabs = tabs.take((tabs.size + 1) / 2)
    val trailingTabs = tabs.drop(leadingTabs.size)
    val shape = LiquidBottomBarDimensions.BarShape

    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(LiquidBottomBarDimensions.BarOuterPadding)
            .fillMaxWidth()
            .height(LiquidBottomBarDimensions.BarHeight)
            .shadow(elevation = 12.dp, shape = shape)
            .background(MaterialTheme.colorScheme.surface, shape)
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant, shape = shape)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabGroup(leadingTabs, selectedTab, onTabSelected, Modifier.weight(1f))
        Spacer(modifier = Modifier.width(LiquidBottomBarDimensions.CenterGap))
        TabGroup(trailingTabs, selectedTab, onTabSelected, Modifier.weight(1f))
    }
}

@PreviewLightDark
@Composable
private fun FloatingBarPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            FloatingBar(tabs = PreviewBottomBarItems.tabs, selectedTab = 2, onTabSelected = {})
        }
    }
}
