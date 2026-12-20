package com.revilla.labs.coinflow.feature.recurring.impl.list.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.core.ui.presentation.icon
import com.revilla.labs.coinflow.feature.recurring.impl.R
import java.time.YearMonth

@Composable
internal fun RecurringExpenseRow(
    recurringExpense: RecurringExpense,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val categoryColors = CoinflowTheme.extendedColors.categories.colorsFor(recurringExpense.category)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = RecurringExpensesDimensions.RowVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(RecurringExpensesDimensions.RowSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(RecurringExpensesDimensions.TileSize)
                .clip(RecurringExpensesDimensions.TileShape)
                .background(categoryColors.container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = recurringExpense.category.icon,
                contentDescription = null,
                tint = categoryColors.content,
                modifier = Modifier.size(RecurringExpensesDimensions.TileIconSize),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RecurringExpensesDimensions.RowTextSpacing),
        ) {
            Text(
                text = recurringExpense.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.recurring_frequency, recurringExpense.dayOfMonth),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(RecurringExpensesDimensions.RowTrailingSpacing),
        ) {
            Text(
                text = AmountFormatter.format(recurringExpense.amount),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            NextChargeChip(nextChargeDate = recurringExpense.nextChargeDate, isPaused = recurringExpense.isPaused)
        }
    }
}

@PreviewLightDark
@Composable
private fun RecurringExpenseRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            RecurringExpenseRow(
                recurringExpense = RecurringExpense(
                    id = 1,
                    name = "Streaming",
                    amount = Money(4_490),
                    category = Category.LEISURE,
                    paymentMethod = PaymentMethod.CARD,
                    dayOfMonth = 10,
                    startMonth = YearMonth.of(2026, 12),
                    lastRegisteredMonth = null,
                    isPaused = false,
                ),
                onClick = {},
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}
