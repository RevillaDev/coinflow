package com.revilla.labs.coinflow.feature.recurring.impl.list.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.feature.recurring.impl.R
import java.time.LocalDate
import java.time.YearMonth

@Composable
internal fun UpcomingChargesSection(
    today: LocalDate?,
    recurringExpenses: List<RecurringExpense>,
    onRecurringExpenseClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(RecurringExpensesDimensions.ListTitleSpacing),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = stringResource(R.string.recurring_upcoming),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .semantics { heading() }
                    .alignByBaseline(),
            )
            if (today != null) {
                Text(
                    text = stringResource(R.string.recurring_today, today.dayAndMonthLabel()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RecurringExpensesDimensions.ListShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(
                    horizontal = RecurringExpensesDimensions.ListHorizontalPadding,
                    vertical = RecurringExpensesDimensions.ListVerticalPadding,
                ),
        ) {
            recurringExpenses.forEachIndexed { index, recurringExpense ->
                RecurringExpenseRow(
                    recurringExpense = recurringExpense,
                    onClick = { onRecurringExpenseClick(recurringExpense.id) },
                )
                if (index < recurringExpenses.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun UpcomingChargesSectionPreview() {
    val streaming = RecurringExpense(
        id = 1,
        name = "Streaming",
        amount = Money(4_490),
        category = Category.LEISURE,
        paymentMethod = PaymentMethod.CARD,
        dayOfMonth = 10,
        startMonth = YearMonth.of(2026, 12),
        lastRegisteredMonth = null,
        isPaused = false,
    )
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            UpcomingChargesSection(
                today = LocalDate.of(2026, 12, 7),
                recurringExpenses = listOf(
                    streaming,
                    streaming.copy(id = 2, name = "Pasaje escolar", category = Category.TRANSPORT, isPaused = true),
                ),
                onRecurringExpenseClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
