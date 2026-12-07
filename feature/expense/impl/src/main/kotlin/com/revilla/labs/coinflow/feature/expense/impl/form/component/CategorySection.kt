package com.revilla.labs.coinflow.feature.expense.impl.form.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.CategoryChip
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.core.ui.presentation.icon
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.expense.impl.R

private const val CATEGORY_COLUMNS = 3

@Composable
internal fun CategorySection(
    selected: Category?,
    onCategorySelected: (Category) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = CoinflowTheme.extendedColors.categories
    FormSection(title = stringResource(R.string.expense_form_category), modifier = modifier) {
        Category.entries.chunked(CATEGORY_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(ExpenseFormDimensions.ItemSpacing)) {
                row.forEach { category ->
                    CategoryChip(
                        label = stringResource(category.labelRes),
                        icon = category.icon,
                        colors = palette.colorsFor(category),
                        selected = category == selected,
                        onClick = { onCategorySelected(category) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategorySectionPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CategorySection(selected = Category.FOOD, onCategorySelected = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
