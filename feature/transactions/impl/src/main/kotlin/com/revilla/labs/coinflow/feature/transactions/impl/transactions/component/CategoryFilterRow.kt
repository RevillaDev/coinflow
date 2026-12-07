package com.revilla.labs.coinflow.feature.transactions.impl.transactions.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.SelectablePill
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.transactions.impl.R

@Composable
internal fun CategoryFilterRow(
    selected: Category?,
    onCategorySelected: (Category?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SelectablePill(
            label = stringResource(R.string.transactions_all_categories),
            selected = selected == null,
            onClick = { onCategorySelected(null) },
        )
        Category.entries.forEach { category ->
            SelectablePill(
                label = stringResource(category.labelRes),
                selected = category == selected,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryFilterRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CategoryFilterRow(
                selected = Category.TRANSPORT,
                onCategorySelected = {},
                contentPadding = PaddingValues(16.dp),
            )
        }
    }
}
