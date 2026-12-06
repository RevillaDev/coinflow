package com.revilla.labs.coinflow

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.revilla.labs.coinflow.core.designsystem.component.BottomBarItem
import com.revilla.labs.coinflow.core.designsystem.component.LiquidBottomBar
import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.navigation.currentTopLevelKey
import com.revilla.labs.coinflow.feature.home.api.HomeKey
import com.revilla.labs.coinflow.navigation.QuickAction
import com.revilla.labs.coinflow.navigation.TopLevelDestination

@Composable
fun CoinflowApp(entryBuilders: Set<EntryBuilder>, modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeKey)
    val navigator = remember(backStack) { Navigator(backStack, startKey = HomeKey) }
    val selectedTab = TopLevelDestination.from(backStack.currentTopLevelKey(TopLevelDestination.keys))
    val isOnTab = backStack.lastOrNull() in TopLevelDestination.keys
    var isQuickActionsMenuExpanded by rememberSaveable { mutableStateOf(false) }

    val closeMenuOrGoBack: () -> Unit = {
        if (isQuickActionsMenuExpanded) {
            isQuickActionsMenuExpanded = false
        } else {
            navigator.goBack()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = closeMenuOrGoBack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entryBuilders.forEach { builder -> builder(navigator) }
            },
        )
        if (isOnTab) {
            LiquidBottomBar(
                tabs = TopLevelDestination.entries.map { destination ->
                    BottomBarItem(destination, stringResource(destination.labelRes), destination.icon)
                },
                selectedTab = selectedTab,
                onTabSelected = { destination -> navigator.navigateToTopLevel(destination.key) },
                quickActions = QuickAction.entries.map { action ->
                    BottomBarItem(action, stringResource(action.labelRes), action.icon)
                },
                isMenuExpanded = isQuickActionsMenuExpanded,
                onMenuToggle = { isQuickActionsMenuExpanded = !isQuickActionsMenuExpanded },
                onQuickActionSelected = { action ->
                    isQuickActionsMenuExpanded = false
                    navigator.navigate(action.key)
                },
                expandMenuLabel = stringResource(R.string.quick_actions_expand),
                collapseMenuLabel = stringResource(R.string.quick_actions_collapse),
            )
        }
    }
    BackHandler(enabled = isQuickActionsMenuExpanded) {
        isQuickActionsMenuExpanded = false
    }
}
