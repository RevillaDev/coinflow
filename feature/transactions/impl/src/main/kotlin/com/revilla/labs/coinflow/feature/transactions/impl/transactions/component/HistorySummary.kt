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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.feature.transactions.impl.R

@Composable
internal fun HistorySummary(count: Int, total: Money, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = pluralStringResource(R.plurals.transactions_count, count, count),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = AmountFormatter.formatAsExpense(total),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@PreviewLightDark
@Composable
private fun HistorySummaryPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HistorySummary(count = 64, total = Money(218_450), modifier = Modifier.padding(16.dp))
        }
    }
}
