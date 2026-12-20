package com.revilla.labs.coinflow.feature.recurring.impl.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.ui.event.ObserveEvents
import com.revilla.labs.coinflow.feature.recurring.api.AddRecurringExpenseKey
import com.revilla.labs.coinflow.feature.recurring.api.EditRecurringExpenseKey
import com.revilla.labs.coinflow.feature.recurring.api.RecurringExpensesKey
import com.revilla.labs.coinflow.feature.recurring.impl.list.RecurringExpensesEvent
import com.revilla.labs.coinflow.feature.recurring.impl.list.RecurringExpensesScreen
import com.revilla.labs.coinflow.feature.recurring.impl.list.RecurringExpensesUiState
import com.revilla.labs.coinflow.feature.recurring.impl.list.RecurringExpensesViewModel

fun EntryProviderScope<NavKey>.recurringEntries(navigator: Navigator) {
    entry<RecurringExpensesKey> {
        val viewModel = hiltViewModel<RecurringExpensesViewModel>()
        val uiState by viewModel.uiState.observeAsState(RecurringExpensesUiState())
        ObserveEvents(viewModel.events) { event ->
            when (event) {
                RecurringExpensesEvent.NavigateBack -> navigator.goBack()
                RecurringExpensesEvent.NavigateToNewRecurringExpense -> navigator.navigate(AddRecurringExpenseKey)
                is RecurringExpensesEvent.NavigateToEditRecurringExpense ->
                    navigator.navigate(EditRecurringExpenseKey(event.recurringExpenseId))
            }
        }
        RecurringExpensesScreen(uiState = uiState, onAction = viewModel::onAction)
    }
    entry<AddRecurringExpenseKey> {
        RecurringExpenseFormEntry(recurringExpenseId = null, navigator = navigator)
    }
    entry<EditRecurringExpenseKey> { key ->
        RecurringExpenseFormEntry(recurringExpenseId = key.recurringExpenseId, navigator = navigator)
    }
}
