package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.BottomBarItem
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun <T> TabGroup(
    tabs: List<BottomBarItem<T>>,
    selectedTab: T?,
    onTabSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            BottomBarTab(
                tab = tab,
                isSelected = tab.value == selectedTab,
                onClick = { onTabSelected(tab.value) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TabGroupPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            TabGroup(
                tabs = PreviewBottomBarItems.tabs.take(2),
                selectedTab = 1,
                onTabSelected = {},
                modifier = Modifier
                    .padding(16.dp)
                    .width(140.dp),
            )
        }
    }
}
