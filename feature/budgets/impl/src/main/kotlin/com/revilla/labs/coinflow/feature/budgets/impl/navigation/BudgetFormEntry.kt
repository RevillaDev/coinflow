package com.revilla.labs.coinflow.feature.budgets.impl.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.ui.event.ObserveEvents
import com.revilla.labs.coinflow.feature.budgets.impl.form.BudgetFormEvent
import com.revilla.labs.coinflow.feature.budgets.impl.form.BudgetFormScreen
import com.revilla.labs.coinflow.feature.budgets.impl.form.BudgetFormUiState
import com.revilla.labs.coinflow.feature.budgets.impl.form.BudgetFormViewModel

@Composable
internal fun BudgetFormEntry(budgetId: Long?, navigator: Navigator) {
    val viewModel = hiltViewModel<BudgetFormViewModel, BudgetFormViewModel.Factory>(
        creationCallback = { factory -> factory.create(budgetId) },
    )
    val uiState by viewModel.uiState.observeAsState(BudgetFormUiState())
    val context = LocalContext.current
    ObserveEvents(viewModel.events) { event ->
        when (event) {
            BudgetFormEvent.NavigateBack -> navigator.goBack()
            is BudgetFormEvent.ShowError -> Toast.makeText(context, event.messageRes, Toast.LENGTH_SHORT).show()
        }
    }
    BudgetFormScreen(uiState = uiState, onAction = viewModel::onAction)
}
