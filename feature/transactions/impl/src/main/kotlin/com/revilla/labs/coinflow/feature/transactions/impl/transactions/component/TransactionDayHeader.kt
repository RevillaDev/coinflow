package com.revilla.labs.coinflow.feature.transactions.impl.transactions.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.feature.transactions.impl.R
import java.time.LocalDate

@Composable
internal fun TransactionDayHeader(
    date: LocalDate,
    today: LocalDate,
    total: Money,
    modifier: Modifier = Modifier,
) {
    val dayLabel = date.shortDayLabel()
    val label = when (date) {
        today -> stringResource(R.string.transactions_today, dayLabel)
        today.minusDays(1) -> stringResource(R.string.transactions_yesterday, dayLabel)
        else -> dayLabel.capitalized()
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { heading() },
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = AmountFormatter.formatAsExpense(total),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun TransactionDayHeaderPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            TransactionDayHeader(
                date = LocalDate.of(2026, 12, 5),
                today = LocalDate.of(2026, 12, 5),
                total = Money(4_800),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
