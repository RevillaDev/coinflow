package com.revilla.labs.coinflow.feature.budgets.impl.form.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.SelectablePill
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.budgets.impl.R

@Composable
internal fun BudgetScopeRow(
    selected: BudgetScope,
    onScopeSelected: (BudgetScope) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.budget_form_scope),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SelectablePill(
                label = stringResource(R.string.budget_form_overall),
                selected = selected == BudgetScope.Overall,
                onClick = { onScopeSelected(BudgetScope.Overall) },
            )
            Category.entries.forEach { category ->
                val scope = BudgetScope.ForCategory(category)
                SelectablePill(
                    label = stringResource(category.labelRes),
                    selected = selected == scope,
                    onClick = { onScopeSelected(scope) },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun BudgetScopeRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BudgetScopeRow(
                selected = BudgetScope.ForCategory(Category.FOOD),
                onScopeSelected = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
