package com.revilla.labs.coinflow.feature.expense.impl.navigation

import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.ui.event.ObserveEvents
import com.revilla.labs.coinflow.feature.expense.api.AddExpenseKey
import com.revilla.labs.coinflow.feature.expense.api.EditExpenseKey
import com.revilla.labs.coinflow.feature.expense.impl.add.AddExpenseEvent
import com.revilla.labs.coinflow.feature.expense.impl.add.AddExpenseScreen
import com.revilla.labs.coinflow.feature.expense.impl.add.AddExpenseUiState
import com.revilla.labs.coinflow.feature.expense.impl.add.AddExpenseViewModel
import com.revilla.labs.coinflow.feature.expense.impl.edit.EditExpenseEvent
import com.revilla.labs.coinflow.feature.expense.impl.edit.EditExpenseScreen
import com.revilla.labs.coinflow.feature.expense.impl.edit.EditExpenseUiState
import com.revilla.labs.coinflow.feature.expense.impl.edit.EditExpenseViewModel

fun EntryProviderScope<NavKey>.expenseEntries(navigator: Navigator) {
    entry<AddExpenseKey> {
        val viewModel = hiltViewModel<AddExpenseViewModel>()
        val uiState by viewModel.uiState.observeAsState(AddExpenseUiState())
        val context = LocalContext.current
        ObserveEvents(viewModel.events) { event ->
            when (event) {
                AddExpenseEvent.NavigateBack -> navigator.goBack()
                is AddExpenseEvent.ShowError -> Toast.makeText(context, event.messageRes, Toast.LENGTH_SHORT).show()
            }
        }
        AddExpenseScreen(uiState = uiState, onAction = viewModel::onAction)
    }
    entry<EditExpenseKey> { key ->
        val viewModel = hiltViewModel<EditExpenseViewModel, EditExpenseViewModel.Factory>(
            creationCallback = { factory -> factory.create(key.expenseId) },
        )
        val uiState by viewModel.uiState.observeAsState(EditExpenseUiState())
        val context = LocalContext.current
        ObserveEvents(viewModel.events) { event ->
            when (event) {
                EditExpenseEvent.NavigateBack -> navigator.goBack()
                is EditExpenseEvent.ShowError -> Toast.makeText(context, event.messageRes, Toast.LENGTH_SHORT).show()
            }
        }
        EditExpenseScreen(uiState = uiState, onAction = viewModel::onAction)
    }
}
