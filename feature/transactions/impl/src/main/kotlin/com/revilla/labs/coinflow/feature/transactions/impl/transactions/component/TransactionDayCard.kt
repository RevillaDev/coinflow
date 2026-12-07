package com.revilla.labs.coinflow.feature.transactions.impl.transactions.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.ui.component.TransactionRow
import java.time.LocalDate

@Composable
internal fun TransactionDayCard(
    expenses: List<Expense>,
    onTransactionClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, TransactionsDimensions.CardShape)
            .padding(horizontal = TransactionsDimensions.CardPadding, vertical = 2.dp),
    ) {
        expenses.forEachIndexed { index, expense ->
            if (index > 0) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            TransactionRow(expense = expense, onClick = { onTransactionClick(expense.id) })
        }
    }
}

@PreviewLightDark
@Composable
private fun TransactionDayCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            TransactionDayCard(
                expenses = listOf(
                    Expense(1, Money(2_100), Category.SHOPPING, PaymentMethod.MOBILE_WALLET, LocalDate.of(2026, 12, 5), "Mercado"),
                    Expense(2, Money(1_200), Category.TRANSPORT, PaymentMethod.CARD, LocalDate.of(2026, 12, 5), "Taxi"),
                ),
                onTransactionClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
