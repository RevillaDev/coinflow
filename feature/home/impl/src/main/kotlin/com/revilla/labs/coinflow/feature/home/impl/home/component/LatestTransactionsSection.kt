package com.revilla.labs.coinflow.feature.home.impl.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.ui.component.TransactionRow
import com.revilla.labs.coinflow.feature.home.impl.R
import java.time.LocalDate

@Composable
internal fun LatestTransactionsSection(
    expenses: List<Expense>,
    onSeeAll: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = stringResource(R.string.home_latest_transactions),
            actionLabel = stringResource(R.string.home_see_all),
            onAction = onSeeAll,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, HomeDimensions.CardShape)
                .padding(horizontal = HomeDimensions.CardPadding, vertical = 4.dp),
        ) {
            if (expenses.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_no_expenses),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
            expenses.forEachIndexed { index, expense ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                TransactionRow(expense = expense, onClick = { onTransactionClick(expense.id) })
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LatestTransactionsSectionPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            LatestTransactionsSection(
                expenses = listOf(
                    Expense(1, Money(2_100), Category.SHOPPING, PaymentMethod.MOBILE_WALLET, LocalDate.of(2026, 12, 5), "Mercado"),
                    Expense(2, Money(1_500), Category.FOOD, PaymentMethod.CASH, LocalDate.of(2026, 12, 5), "Menú del día"),
                    Expense(3, Money(1_200), Category.TRANSPORT, PaymentMethod.CARD, LocalDate.of(2026, 12, 4), "Taxi"),
                ),
                onSeeAll = {},
                onTransactionClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LatestTransactionsSectionEmptyPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            LatestTransactionsSection(
                expenses = emptyList(),
                onSeeAll = {},
                onTransactionClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
