package com.revilla.labs.coinflow.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.ui.R
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.core.ui.presentation.icon
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import java.time.LocalDate

private val CategoryIconContainerSize = 40.dp
private val CategoryIconSize = 20.dp
private val CategoryIconShape = RoundedCornerShape(12.dp)

@Composable
fun TransactionRow(
    expense: Expense,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val categoryColors = CoinflowTheme.extendedColors.categories.colorsFor(expense.category)
    val categoryLabel = stringResource(expense.category.labelRes)
    val details = stringResource(
        R.string.transaction_details,
        categoryLabel,
        stringResource(expense.paymentMethod.labelRes),
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(CategoryIconContainerSize)
                .clip(CategoryIconShape)
                .background(categoryColors.container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = expense.category.icon,
                contentDescription = null,
                tint = categoryColors.content,
                modifier = Modifier.size(CategoryIconSize),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = expense.note.ifBlank { categoryLabel },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = details,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = AmountFormatter.formatAsExpense(expense.amount),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@PreviewLightDark
@Composable
private fun TransactionRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                TransactionRow(
                    expense = Expense(
                        id = 1,
                        amount = Money(2_100),
                        category = Category.FOOD,
                        paymentMethod = PaymentMethod.MOBILE_WALLET,
                        date = LocalDate.of(2026, 11, 22),
                        note = "Mercado",
                    ),
                    onClick = {},
                )
                TransactionRow(
                    expense = Expense(
                        id = 2,
                        amount = Money(1_200),
                        category = Category.TRANSPORT,
                        paymentMethod = PaymentMethod.CARD,
                        date = LocalDate.of(2026, 11, 22),
                        note = "",
                    ),
                    onClick = {},
                )
            }
        }
    }
}
