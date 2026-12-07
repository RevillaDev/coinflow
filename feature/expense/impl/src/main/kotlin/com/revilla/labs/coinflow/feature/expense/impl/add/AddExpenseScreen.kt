package com.revilla.labs.coinflow.feature.expense.impl.add

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.feature.expense.impl.add.component.AddExpenseDimensions
import com.revilla.labs.coinflow.feature.expense.impl.add.component.AddExpenseTopBar
import com.revilla.labs.coinflow.feature.expense.impl.add.component.AmountCard
import com.revilla.labs.coinflow.feature.expense.impl.add.component.CategorySection
import com.revilla.labs.coinflow.feature.expense.impl.add.component.DateRow
import com.revilla.labs.coinflow.feature.expense.impl.add.component.ExpenseDatePicker
import com.revilla.labs.coinflow.feature.expense.impl.add.component.NoteRow
import com.revilla.labs.coinflow.feature.expense.impl.add.component.PaymentMethodSection
import com.revilla.labs.coinflow.feature.expense.impl.add.component.SaveExpenseButton
import java.time.LocalDate

@Composable
fun AddExpenseScreen(
    uiState: AddExpenseUiState,
    onAction: (AddExpenseAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = AddExpenseDimensions.ScreenPadding),
    ) {
        AddExpenseTopBar(
            onBack = { onAction(AddExpenseAction.BackClicked) },
            modifier = Modifier.padding(top = 16.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(AddExpenseDimensions.SectionSpacing),
        ) {
            AmountCard(
                amount = uiState.amount,
                errorRes = uiState.amountErrorRes,
                onAmountChange = { amount -> onAction(AddExpenseAction.AmountChanged(amount)) },
            )
            CategorySection(
                selected = uiState.category,
                onCategorySelected = { category -> onAction(AddExpenseAction.CategorySelected(category)) },
            )
            PaymentMethodSection(
                selected = uiState.paymentMethod,
                onPaymentMethodSelected = { paymentMethod ->
                    onAction(AddExpenseAction.PaymentMethodSelected(paymentMethod))
                },
            )
            DateRow(
                date = uiState.date,
                isToday = uiState.isDateToday,
                onClick = { onAction(AddExpenseAction.DateClicked) },
            )
            NoteRow(
                note = uiState.note,
                onNoteChange = { note -> onAction(AddExpenseAction.NoteChanged(note)) },
            )
        }
        SaveExpenseButton(
            enabled = uiState.isSaveEnabled,
            onClick = { onAction(AddExpenseAction.SaveClicked) },
            modifier = Modifier.padding(bottom = 24.dp),
        )
    }
    if (uiState.isDatePickerVisible) {
        ExpenseDatePicker(
            date = uiState.date,
            onDateSelected = { date -> onAction(AddExpenseAction.DateSelected(date)) },
            onDismiss = { onAction(AddExpenseAction.DatePickerDismissed) },
        )
    }
}

@PreviewLightDark
@Composable
private fun AddExpenseScreenEmptyPreview() {
    CoinflowTheme {
        AddExpenseScreen(
            uiState = AddExpenseUiState(date = LocalDate.of(2026, 12, 5), isDateToday = true),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun AddExpenseScreenFilledPreview() {
    CoinflowTheme {
        AddExpenseScreen(
            uiState = AddExpenseUiState(
                amount = "35.90",
                category = Category.FOOD,
                paymentMethod = PaymentMethod.MOBILE_WALLET,
                date = LocalDate.of(2026, 12, 3),
                isDateToday = false,
                note = "Almuerzo con el equipo",
            ),
            onAction = {},
        )
    }
}
