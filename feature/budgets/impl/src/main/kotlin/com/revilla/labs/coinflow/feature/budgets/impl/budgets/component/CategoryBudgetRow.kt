package com.revilla.labs.coinflow.feature.budgets.impl.budgets.component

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetProgress
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.BudgetStatus
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.core.ui.presentation.icon
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.budgets.impl.R
import java.time.YearMonth

private val IconBoxSize = 36.dp
private val IconSize = 18.dp
private val IconShape = RoundedCornerShape(11.dp)

@Composable
internal fun CategoryBudgetRow(
    category: Category,
    progress: BudgetProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = CoinflowTheme.extendedColors
    val scheme = MaterialTheme.colorScheme
    val categoryColors = extended.categories.colorsFor(category)
    val status = progress.status
    val statusText = when (status) {
        BudgetStatus.ON_TRACK ->
            stringResource(R.string.budgets_status_on_track, AmountFormatter.format(progress.remaining))
        BudgetStatus.NEAR_LIMIT ->
            stringResource(R.string.budgets_status_near_limit, AmountFormatter.format(progress.remaining))
        BudgetStatus.OVER_BUDGET ->
            stringResource(R.string.budgets_status_over, AmountFormatter.format(Money.ZERO - progress.remaining))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(IconBoxSize)
                    .background(categoryColors.container, IconShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = categoryColors.content,
                    modifier = Modifier.size(IconSize),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = stringResource(category.labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (status == BudgetStatus.ON_TRACK) FontWeight.Normal else FontWeight.SemiBold,
                    color = status.textColor(scheme, extended),
                )
            }
            Text(
                text = stringResource(
                    R.string.budgets_spent_of_limit,
                    AmountFormatter.format(progress.spent),
                    AmountFormatter.format(progress.budget.limit),
                ),
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
        }
        BudgetProgressBar(
            progress = progress.share,
            color = status.barColor(scheme, extended),
            trackColor = scheme.surfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun CategoryBudgetRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CategoryBudgetRow(
                category = Category.TRANSPORT,
                progress = BudgetProgress(
                    Budget(
                        id = 3,
                        month = YearMonth.of(2026, 12),
                        scope = BudgetScope.ForCategory(Category.TRANSPORT),
                        limit = Money(40_000),
                    ),
                    Money(41_200),
                ),
                onClick = {},
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}
