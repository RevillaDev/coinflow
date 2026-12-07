package com.revilla.labs.coinflow.feature.transactions.impl.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.ui.event.ObserveEvents
import com.revilla.labs.coinflow.feature.expense.api.EditExpenseKey
import com.revilla.labs.coinflow.feature.transactions.api.TransactionsKey
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.TransactionsEvent
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.TransactionsScreen
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.TransactionsUiState
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.TransactionsViewModel

fun EntryProviderScope<NavKey>.transactionsEntries(navigator: Navigator) {
    entry<TransactionsKey> {
        val viewModel = hiltViewModel<TransactionsViewModel>()
        val uiState by viewModel.uiState.observeAsState(TransactionsUiState())
        ObserveEvents(viewModel.events) { event ->
            when (event) {
                is TransactionsEvent.NavigateToEditExpense -> navigator.navigate(EditExpenseKey(event.expenseId))
            }
        }
        TransactionsScreen(uiState = uiState, onAction = viewModel::onAction)
    }
}
