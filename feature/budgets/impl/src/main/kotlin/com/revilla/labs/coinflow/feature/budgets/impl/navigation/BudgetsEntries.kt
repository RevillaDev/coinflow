package com.revilla.labs.coinflow.feature.budgets.impl.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.ui.event.ObserveEvents
import com.revilla.labs.coinflow.feature.budgets.api.AddBudgetKey
import com.revilla.labs.coinflow.feature.budgets.api.BudgetsKey
import com.revilla.labs.coinflow.feature.budgets.api.EditBudgetKey
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.BudgetsEvent
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.BudgetsScreen
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.BudgetsUiState
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.BudgetsViewModel

fun EntryProviderScope<NavKey>.budgetsEntries(navigator: Navigator) {
    entry<BudgetsKey> {
        val viewModel = hiltViewModel<BudgetsViewModel>()
        val uiState by viewModel.uiState.observeAsState(BudgetsUiState())
        ObserveEvents(viewModel.events) { event ->
            when (event) {
                BudgetsEvent.NavigateToAddBudget -> navigator.navigate(AddBudgetKey)
                is BudgetsEvent.NavigateToEditBudget -> navigator.navigate(EditBudgetKey(event.budgetId))
            }
        }
        BudgetsScreen(uiState = uiState, onAction = viewModel::onAction)
    }
    entry<AddBudgetKey> {
        BudgetFormEntry(budgetId = null, navigator = navigator)
    }
    entry<EditBudgetKey> { key ->
        BudgetFormEntry(budgetId = key.budgetId, navigator = navigator)
    }
}
