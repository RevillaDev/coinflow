package com.revilla.labs.coinflow.feature.budgets.impl.budgets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetProgress
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.feature.budgets.impl.R
import java.time.YearMonth

@Composable
internal fun CategoryBudgetsCard(
    budgets: List<BudgetProgress>,
    onBudgetClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, BudgetsDimensions.CardShape)
            .padding(horizontal = BudgetsDimensions.CardPadding, vertical = 4.dp),
    ) {
        if (budgets.isEmpty()) {
            Text(
                text = stringResource(R.string.budgets_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
        budgets.forEachIndexed { index, progress ->
            val scope = progress.budget.scope
            if (scope is BudgetScope.ForCategory) {
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                CategoryBudgetRow(
                    category = scope.category,
                    progress = progress,
                    onClick = { onBudgetClick(progress.budget.id) },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryBudgetsCardPreview() {
    val month = YearMonth.of(2026, 12)
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CategoryBudgetsCard(
                budgets = listOf(
                    BudgetProgress(Budget(2, month, BudgetScope.ForCategory(Category.FOOD), Money(90_000)), Money(74_230)),
                    BudgetProgress(Budget(3, month, BudgetScope.ForCategory(Category.TRANSPORT), Money(40_000)), Money(41_200)),
                    BudgetProgress(Budget(4, month, BudgetScope.ForCategory(Category.UTILITIES), Money(45_000)), Money(38_620)),
                ),
                onBudgetClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
