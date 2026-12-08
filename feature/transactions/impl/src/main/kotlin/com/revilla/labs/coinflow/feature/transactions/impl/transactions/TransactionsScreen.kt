package com.revilla.labs.coinflow.feature.transactions.impl.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.LiquidBottomBarDefaults
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.feature.transactions.impl.R
import com.revilla.labs.coinflow.feature.transactions.impl.domain.TransactionDay
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.component.CategoryFilterRow
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.component.HistoryEmptyMessage
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.component.HistorySummary
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.component.SearchField
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.component.TransactionDayCard
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.component.TransactionDayHeader
import com.revilla.labs.coinflow.feature.transactions.impl.transactions.component.TransactionsDimensions
import java.time.LocalDate

@Composable
fun TransactionsScreen(
    uiState: TransactionsUiState,
    onAction: (TransactionsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val screenPadding = TransactionsDimensions.ScreenPadding
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(TransactionsDimensions.SectionSpacing),
    ) {
        Text(
            text = stringResource(R.string.transactions_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }.padding(horizontal = screenPadding),
        )
        SearchField(
            query = uiState.query,
            onQueryChange = { query -> onAction(TransactionsAction.QueryChanged(query)) },
            modifier = Modifier.padding(horizontal = screenPadding),
        )
        CategoryFilterRow(
            selected = uiState.selectedCategory,
            onCategorySelected = { category -> onAction(TransactionsAction.CategorySelected(category)) },
            contentPadding = PaddingValues(horizontal = screenPadding),
        )
        if (uiState.isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            HistorySummary(
                count = uiState.count,
                total = uiState.total,
                modifier = Modifier.padding(horizontal = screenPadding),
            )
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = screenPadding,
                    end = screenPadding,
                    bottom = LiquidBottomBarDefaults.ContentBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (uiState.days.isEmpty()) {
                    item(key = "empty") {
                        HistoryEmptyMessage(isFiltered = uiState.query.isNotBlank() || uiState.selectedCategory != null)
                    }
                }
                uiState.days.forEach { day ->
                    item(key = "header-${day.date}") {
                        TransactionDayHeader(
                            date = day.date,
                            today = uiState.today,
                            total = day.total,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    item(key = "day-${day.date}") {
                        TransactionDayCard(
                            expenses = day.expenses,
                            onTransactionClick = { expenseId -> onAction(TransactionsAction.TransactionClicked(expenseId)) },
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TransactionsScreenPreview() {
    val today = LocalDate.of(2026, 12, 5)
    CoinflowTheme {
        TransactionsScreen(
            uiState = TransactionsUiState(
                days = listOf(
                    TransactionDay(
                        date = today,
                        total = Money(4_800),
                        expenses = listOf(
                            Expense(3, Money(2_100), Category.SHOPPING, PaymentMethod.MOBILE_WALLET, today, "Mercado"),
                            Expense(2, Money(1_500), Category.FOOD, PaymentMethod.CASH, today, "Menú del día"),
                            Expense(1, Money(1_200), Category.TRANSPORT, PaymentMethod.CARD, today, "Taxi"),
                        ),
                    ),
                    TransactionDay(
                        date = today.minusDays(1),
                        total = Money(15_640),
                        expenses = listOf(
                            Expense(5, Money(9_640), Category.UTILITIES, PaymentMethod.CARD, today.minusDays(1), "Recibo de luz"),
                            Expense(4, Money(6_000), Category.LEISURE, PaymentMethod.CARD, today.minusDays(1), "Cine"),
                        ),
                    ),
                ),
                count = 5,
                total = Money(20_440),
                today = today,
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun TransactionsScreenNoResultsPreview() {
    CoinflowTheme {
        TransactionsScreen(
            uiState = TransactionsUiState(query = "cine", today = LocalDate.of(2026, 12, 5), isLoading = false),
            onAction = {},
        )
    }
}
