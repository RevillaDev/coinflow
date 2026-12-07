package com.revilla.labs.coinflow.feature.expense.impl.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.feature.expense.impl.R
import com.revilla.labs.coinflow.feature.expense.impl.edit.component.DeleteExpenseButton
import com.revilla.labs.coinflow.feature.expense.impl.edit.component.DeleteExpenseDialog
import com.revilla.labs.coinflow.feature.expense.impl.form.component.ExpenseDatePicker
import com.revilla.labs.coinflow.feature.expense.impl.form.component.ExpenseFormDimensions
import com.revilla.labs.coinflow.feature.expense.impl.form.component.ExpenseFormFields
import com.revilla.labs.coinflow.feature.expense.impl.form.component.ExpenseFormTopBar
import com.revilla.labs.coinflow.feature.expense.impl.form.component.SaveExpenseButton
import java.time.LocalDate

@Composable
fun EditExpenseScreen(
    uiState: EditExpenseUiState,
    onAction: (EditExpenseAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = ExpenseFormDimensions.ScreenPadding),
    ) {
        ExpenseFormTopBar(
            title = stringResource(R.string.edit_expense_title),
            onBack = { onAction(EditExpenseAction.BackClicked) },
            modifier = Modifier.padding(top = 16.dp),
        )
        if (uiState.isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            ExpenseFormFields(
                amount = uiState.amount,
                amountErrorRes = uiState.amountErrorRes,
                category = uiState.category,
                paymentMethod = uiState.paymentMethod,
                date = uiState.date,
                isDateToday = uiState.isDateToday,
                note = uiState.note,
                onAmountChange = { amount -> onAction(EditExpenseAction.AmountChanged(amount)) },
                onCategorySelected = { category -> onAction(EditExpenseAction.CategorySelected(category)) },
                onPaymentMethodSelected = { paymentMethod -> onAction(EditExpenseAction.PaymentMethodSelected(paymentMethod)) },
                onDateClick = { onAction(EditExpenseAction.DateClicked) },
                onNoteChange = { note -> onAction(EditExpenseAction.NoteChanged(note)) },
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
            )
            Column(
                modifier = Modifier.padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SaveExpenseButton(
                    label = stringResource(R.string.edit_expense_save),
                    enabled = uiState.isSaveEnabled,
                    onClick = { onAction(EditExpenseAction.SaveClicked) },
                )
                DeleteExpenseButton(onClick = { onAction(EditExpenseAction.DeleteClicked) })
            }
        }
    }
    if (uiState.isDatePickerVisible) {
        ExpenseDatePicker(
            date = uiState.date,
            onDateSelected = { date -> onAction(EditExpenseAction.DateSelected(date)) },
            onDismiss = { onAction(EditExpenseAction.DatePickerDismissed) },
        )
    }
    if (uiState.isDeleteConfirmationVisible) {
        DeleteExpenseDialog(
            onConfirm = { onAction(EditExpenseAction.DeleteConfirmed) },
            onDismiss = { onAction(EditExpenseAction.DeleteDismissed) },
        )
    }
}

@PreviewLightDark
@Composable
private fun EditExpenseScreenPreview() {
    CoinflowTheme {
        EditExpenseScreen(
            uiState = EditExpenseUiState(
                amount = "12.50",
                category = Category.TRANSPORT,
                paymentMethod = PaymentMethod.CARD,
                date = LocalDate.of(2026, 12, 3),
                note = "Taxi",
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun EditExpenseScreenLoadingPreview() {
    CoinflowTheme {
        EditExpenseScreen(uiState = EditExpenseUiState(), onAction = {})
    }
}
