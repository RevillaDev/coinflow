package com.revilla.labs.coinflow.feature.recurring.impl.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.feature.recurring.impl.list.component.RecurringEmptyCard
import com.revilla.labs.coinflow.feature.recurring.impl.list.component.RecurringExpensesDimensions
import com.revilla.labs.coinflow.feature.recurring.impl.list.component.RecurringExpensesTopBar
import com.revilla.labs.coinflow.feature.recurring.impl.list.component.RecurringNote
import com.revilla.labs.coinflow.feature.recurring.impl.list.component.RecurringTotalCard
import com.revilla.labs.coinflow.feature.recurring.impl.list.component.UpcomingChargesSection
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun RecurringExpensesScreen(
    uiState: RecurringExpensesUiState,
    onAction: (RecurringExpensesAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                start = RecurringExpensesDimensions.ScreenHorizontalPadding,
                end = RecurringExpensesDimensions.ScreenHorizontalPadding,
                top = RecurringExpensesDimensions.ScreenTopPadding,
                bottom = RecurringExpensesDimensions.ScreenBottomPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(RecurringExpensesDimensions.SectionSpacing),
    ) {
        RecurringExpensesTopBar(
            onBack = { onAction(RecurringExpensesAction.BackClicked) },
            onAdd = { onAction(RecurringExpensesAction.AddClicked) },
        )
        if (!uiState.isLoading) {
            val hasRecurringExpenses = uiState.recurringExpenses.isNotEmpty()
            RecurringTotalCard(
                monthlyTotal = uiState.monthlyTotal,
                activeCount = uiState.activeCount,
                daysUntilNextCharge = uiState.daysUntilNextCharge,
                hasRecurringExpenses = hasRecurringExpenses,
            )
            if (hasRecurringExpenses) {
                UpcomingChargesSection(
                    today = uiState.today,
                    recurringExpenses = uiState.recurringExpenses,
                    onRecurringExpenseClick = { id -> onAction(RecurringExpensesAction.RecurringExpenseClicked(id)) },
                )
                RecurringNote()
            } else {
                RecurringEmptyCard(onAdd = { onAction(RecurringExpensesAction.AddClicked) })
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RecurringExpensesScreenPreview() {
    val streaming = RecurringExpense(
        id = 1,
        name = "Streaming",
        amount = Money(4_490),
        category = Category.LEISURE,
        paymentMethod = PaymentMethod.CARD,
        dayOfMonth = 10,
        startMonth = YearMonth.of(2026, 11),
        lastRegisteredMonth = YearMonth.of(2026, 11),
        isPaused = false,
    )
    CoinflowTheme {
        RecurringExpensesScreen(
            uiState = RecurringExpensesUiState(
                today = LocalDate.of(2026, 12, 7),
                monthlyTotal = Money(124_490),
                activeCount = 2,
                daysUntilNextCharge = 3,
                recurringExpenses = listOf(
                    streaming,
                    streaming.copy(
                        id = 2,
                        name = "Alquiler",
                        amount = Money(120_000),
                        category = Category.UTILITIES,
                        dayOfMonth = 1,
                        lastRegisteredMonth = YearMonth.of(2026, 12),
                    ),
                    streaming.copy(id = 3, name = "Pasaje escolar", category = Category.TRANSPORT, isPaused = true),
                ),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun RecurringExpensesScreenEmptyPreview() {
    CoinflowTheme {
        RecurringExpensesScreen(
            uiState = RecurringExpensesUiState(today = LocalDate.of(2026, 12, 7), isLoading = false),
            onAction = {},
        )
    }
}
