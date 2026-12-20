package com.revilla.labs.coinflow.feature.recurring.impl.list.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.feature.recurring.impl.R

@Composable
internal fun RecurringTotalCard(
    monthlyTotal: Money,
    activeCount: Int,
    daysUntilNextCharge: Long?,
    hasRecurringExpenses: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CoinflowTheme.extendedColors.summaryCard
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RecurringExpensesDimensions.TotalCardShape)
            .background(colors.container)
            .padding(
                horizontal = RecurringExpensesDimensions.TotalCardHorizontalPadding,
                vertical = RecurringExpensesDimensions.TotalCardVerticalPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(RecurringExpensesDimensions.TotalCardSpacing),
    ) {
        Text(
            text = stringResource(R.string.recurring_monthly_label),
            style = MaterialTheme.typography.bodySmall,
            color = colors.secondaryContent,
        )
        Text(
            text = AmountFormatter.format(monthlyTotal),
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = RecurringExpensesDimensions.TotalFontSize,
                lineHeight = RecurringExpensesDimensions.TotalLineHeight,
            ),
            color = colors.content,
        )
        Text(
            text = statusText(activeCount, daysUntilNextCharge, hasRecurringExpenses),
            style = MaterialTheme.typography.bodySmall,
            color = colors.secondaryContent,
        )
    }
}

@Composable
private fun statusText(activeCount: Int, daysUntilNextCharge: Long?, hasRecurringExpenses: Boolean): AnnotatedString {
    if (!hasRecurringExpenses) return AnnotatedString(stringResource(R.string.recurring_none))
    if (activeCount == 0 || daysUntilNextCharge == null) {
        return AnnotatedString(stringResource(R.string.recurring_none_active))
    }
    val due = when (daysUntilNextCharge) {
        0L -> stringResource(R.string.recurring_due_today)
        1L -> stringResource(R.string.recurring_due_tomorrow)
        else -> pluralStringResource(
            R.plurals.recurring_due_in_days,
            daysUntilNextCharge.toInt(),
            daysUntilNextCharge.toInt(),
        )
    }
    val text = stringResource(
        R.string.recurring_next_due,
        pluralStringResource(R.plurals.recurring_active_count, activeCount, activeCount),
        due,
    )
    val dueStart = text.lastIndexOf(due)
    val accent = CoinflowTheme.extendedColors.summaryCard.accent
    return buildAnnotatedString {
        append(text)
        if (dueStart >= 0) {
            addStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold), dueStart, dueStart + due.length)
        }
    }
}

@PreviewLightDark
@Composable
private fun RecurringTotalCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringTotalCard(
                monthlyTotal = Money(149_470),
                activeCount = 5,
                daysUntilNextCharge = 3,
                hasRecurringExpenses = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
