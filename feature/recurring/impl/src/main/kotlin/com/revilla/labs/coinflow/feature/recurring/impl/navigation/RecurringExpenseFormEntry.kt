package com.revilla.labs.coinflow.feature.recurring.impl.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.ui.event.ObserveEvents
import com.revilla.labs.coinflow.feature.recurring.impl.form.RecurringExpenseFormEvent
import com.revilla.labs.coinflow.feature.recurring.impl.form.RecurringExpenseFormScreen
import com.revilla.labs.coinflow.feature.recurring.impl.form.RecurringExpenseFormUiState
import com.revilla.labs.coinflow.feature.recurring.impl.form.RecurringExpenseFormViewModel

@Composable
internal fun RecurringExpenseFormEntry(recurringExpenseId: Long?, navigator: Navigator) {
    val viewModel = hiltViewModel<RecurringExpenseFormViewModel, RecurringExpenseFormViewModel.Factory>(
        creationCallback = { factory -> factory.create(recurringExpenseId) },
    )
    val uiState by viewModel.uiState.observeAsState(RecurringExpenseFormUiState())
    val context = LocalContext.current
    ObserveEvents(viewModel.events) { event ->
        when (event) {
            RecurringExpenseFormEvent.NavigateBack -> navigator.goBack()
            is RecurringExpenseFormEvent.ShowError ->
                Toast.makeText(context, event.messageRes, Toast.LENGTH_SHORT).show()
        }
    }
    RecurringExpenseFormScreen(uiState = uiState, onAction = viewModel::onAction)
}
