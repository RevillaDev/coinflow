package com.revilla.labs.coinflow.feature.statistics.impl.statistics.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.feature.statistics.impl.R
import java.time.YearMonth

private val MaxBarHeight = 110.dp

@Composable
internal fun MonthlyTrendCard(
    trend: List<MonthSpending>,
    average: Money,
    modifier: Modifier = Modifier,
) {
    val highest = trend.maxOfOrNull { month -> month.amount.minorUnits }?.takeIf { amount -> amount > 0 } ?: 1L
    val description = stringResource(
        R.string.statistics_trend_description,
        trend.map { month ->
            stringResource(R.string.statistics_trend_item, month.month.fullName(), AmountFormatter.format(month.amount))
        }.joinToString("; "),
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, StatisticsDimensions.CardShape)
            .padding(StatisticsDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.statistics_last_six_months),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.statistics_average, AmountFormatter.format(average)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = description },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            trend.forEachIndexed { index, month ->
                MonthBar(
                    spending = month,
                    fraction = month.amount.minorUnits.toFloat() / highest,
                    maxBarHeight = MaxBarHeight,
                    isCurrentMonth = index == trend.lastIndex,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MonthlyTrendCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            MonthlyTrendCard(
                trend = listOf(241_000L, 205_000L, 263_000L, 229_000L, 248_000L, 218_450L).mapIndexed { index, amount ->
                    MonthSpending(YearMonth.of(2026, 7 + index), Money(amount))
                },
                average = Money(234_075),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
