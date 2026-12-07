package com.revilla.labs.coinflow.feature.home.impl.home.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.SummaryCard
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.feature.home.impl.R

@Composable
internal fun MonthSummaryCard(
    spent: Money,
    budget: Money?,
    remaining: Money?,
    budgetProgress: Float,
    daysLeft: Int,
    isMonthClosed: Boolean,
    modifier: Modifier = Modifier,
) {
    SummaryCard(
        title = stringResource(R.string.home_spent_this_month),
        amount = AmountFormatter.format(spent),
        budgetDescription = if (budget == null) {
            stringResource(R.string.home_no_budget)
        } else {
            stringResource(R.string.home_budget_of, AmountFormatter.format(budget))
        },
        progress = budgetProgress,
        remaining = when {
            remaining == null -> ""
            remaining < Money.ZERO ->
                stringResource(R.string.home_over_budget, AmountFormatter.format(Money.ZERO - remaining))
            else -> stringResource(R.string.home_remaining, AmountFormatter.format(remaining))
        },
        daysLeft = if (isMonthClosed) {
            stringResource(R.string.home_month_closed)
        } else {
            pluralStringResource(R.plurals.home_days_left, daysLeft, daysLeft)
        },
        modifier = modifier,
    )
}

@PreviewLightDark
@Composable
private fun MonthSummaryCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            MonthSummaryCard(
                spent = Money(218_450),
                budget = Money(300_000),
                remaining = Money(81_550),
                budgetProgress = 0.73f,
                daysLeft = 8,
                isMonthClosed = false,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
