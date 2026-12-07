package com.revilla.labs.coinflow.feature.budgets.impl.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.feature.budgets.impl.R
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.component.monthName
import com.revilla.labs.coinflow.feature.budgets.impl.form.component.BudgetFormDimensions
import com.revilla.labs.coinflow.feature.budgets.impl.form.component.BudgetFormTopBar
import com.revilla.labs.coinflow.feature.budgets.impl.form.component.BudgetLimitCard
import com.revilla.labs.coinflow.feature.budgets.impl.form.component.BudgetScopeRow
import com.revilla.labs.coinflow.feature.budgets.impl.form.component.DeleteBudgetButton
import com.revilla.labs.coinflow.feature.budgets.impl.form.component.DeleteBudgetDialog
import com.revilla.labs.coinflow.feature.budgets.impl.form.component.SaveBudgetButton
import java.time.YearMonth
import java.util.Locale

@Composable
fun BudgetFormScreen(
    uiState: BudgetFormUiState,
    onAction: (BudgetFormAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = BudgetFormDimensions.ScreenPadding),
    ) {
        BudgetFormTopBar(
            title = stringResource(if (uiState.isEditing) R.string.budget_form_edit_title else R.string.budget_form_new_title),
            onBack = { onAction(BudgetFormAction.BackClicked) },
            modifier = Modifier.padding(top = 16.dp),
        )
        if (uiState.isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(BudgetFormDimensions.SectionSpacing),
            ) {
                Text(
                    text = stringResource(
                        R.string.budget_form_month,
                        uiState.month.monthName().lowercase(Locale.forLanguageTag("es-PE")),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                BudgetLimitCard(
                    limit = uiState.limit,
                    errorRes = uiState.limitErrorRes,
                    onLimitChange = { limit -> onAction(BudgetFormAction.LimitChanged(limit)) },
                )
                BudgetScopeRow(
                    selected = uiState.scope,
                    onScopeSelected = { scope -> onAction(BudgetFormAction.ScopeSelected(scope)) },
                )
            }
            Column(
                modifier = Modifier.padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SaveBudgetButton(enabled = uiState.isSaveEnabled, onClick = { onAction(BudgetFormAction.SaveClicked) })
                if (uiState.isEditing) {
                    DeleteBudgetButton(onClick = { onAction(BudgetFormAction.DeleteClicked) })
                }
            }
        }
    }
    if (uiState.isDeleteConfirmationVisible) {
        DeleteBudgetDialog(
            onConfirm = { onAction(BudgetFormAction.DeleteConfirmed) },
            onDismiss = { onAction(BudgetFormAction.DeleteDismissed) },
        )
    }
}

@PreviewLightDark
@Composable
private fun BudgetFormScreenNewPreview() {
    CoinflowTheme {
        BudgetFormScreen(uiState = BudgetFormUiState(month = YearMonth.of(2026, 12), isLoading = false), onAction = {})
    }
}

@PreviewLightDark
@Composable
private fun BudgetFormScreenEditPreview() {
    CoinflowTheme {
        BudgetFormScreen(
            uiState = BudgetFormUiState(
                isEditing = true,
                month = YearMonth.of(2026, 12),
                scope = BudgetScope.ForCategory(Category.FOOD),
                limit = "400.00",
                isLoading = false,
            ),
            onAction = {},
        )
    }
}
