package com.revilla.labs.coinflow.feature.home.impl.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.ui.event.ObserveEvents
import com.revilla.labs.coinflow.feature.expense.api.EditExpenseKey
import com.revilla.labs.coinflow.feature.home.api.HomeKey
import com.revilla.labs.coinflow.feature.home.impl.home.HomeEvent
import com.revilla.labs.coinflow.feature.home.impl.home.HomeScreen
import com.revilla.labs.coinflow.feature.home.impl.home.HomeUiState
import com.revilla.labs.coinflow.feature.home.impl.home.HomeViewModel
import com.revilla.labs.coinflow.feature.settings.api.SettingsKey
import com.revilla.labs.coinflow.feature.statistics.api.StatisticsKey
import com.revilla.labs.coinflow.feature.transactions.api.TransactionsKey

fun EntryProviderScope<NavKey>.homeEntries(navigator: Navigator) {
    entry<HomeKey> {
        val viewModel = hiltViewModel<HomeViewModel>()
        val uiState by viewModel.uiState.observeAsState(HomeUiState())
        ObserveEvents(viewModel.events) { event ->
            when (event) {
                HomeEvent.NavigateToStatistics -> navigator.navigateToTopLevel(StatisticsKey)
                HomeEvent.NavigateToSettings -> navigator.navigate(SettingsKey)
                HomeEvent.NavigateToTransactions -> navigator.navigateToTopLevel(TransactionsKey)
                is HomeEvent.NavigateToEditExpense -> navigator.navigate(EditExpenseKey(event.expenseId))
            }
        }
        HomeScreen(uiState = uiState, onAction = viewModel::onAction)
    }
}
