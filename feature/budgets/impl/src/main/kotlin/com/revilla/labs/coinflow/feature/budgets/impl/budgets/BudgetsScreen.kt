package com.revilla.labs.coinflow.feature.budgets.impl.budgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.LiquidBottomBarDefaults
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetProgress
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.component.BudgetStatusChips
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.component.BudgetsDimensions
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.component.BudgetsHeader
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.component.CategoryBudgetsCard
import com.revilla.labs.coinflow.feature.budgets.impl.budgets.component.OverallBudgetCard
import java.time.YearMonth

@Composable
fun BudgetsScreen(
    uiState: BudgetsUiState,
    onAction: (BudgetsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = BudgetsDimensions.ScreenPadding)
                    .padding(top = 20.dp, bottom = LiquidBottomBarDefaults.ContentBottomPadding),
                verticalArrangement = Arrangement.spacedBy(BudgetsDimensions.SectionSpacing),
            ) {
                BudgetsHeader(onAddBudget = { onAction(BudgetsAction.AddBudgetClicked) })
                OverallBudgetCard(
                    month = uiState.month,
                    overall = uiState.overall,
                    onClick = {
                        val overall = uiState.overall
                        onAction(
                            if (overall == null) {
                                BudgetsAction.AddBudgetClicked
                            } else {
                                BudgetsAction.BudgetClicked(overall.budget.id)
                            },
                        )
                    },
                )
                BudgetStatusChips(
                    overBudgetCount = uiState.overBudgetCount,
                    nearLimitCount = uiState.nearLimitCount,
                    onTrackCount = uiState.onTrackCount,
                )
                CategoryBudgetsCard(
                    budgets = uiState.categoryBudgets,
                    onBudgetClick = { budgetId -> onAction(BudgetsAction.BudgetClicked(budgetId)) },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun BudgetsScreenPreview() {
    val month = YearMonth.of(2026, 12)
    CoinflowTheme {
        BudgetsScreen(
            uiState = BudgetsUiState(
                month = month,
                overall = BudgetProgress(Budget(1, month, BudgetScope.Overall, Money(300_000)), Money(218_450)),
                categoryBudgets = listOf(
                    BudgetProgress(Budget(2, month, BudgetScope.ForCategory(Category.FOOD), Money(90_000)), Money(74_230)),
                    BudgetProgress(Budget(3, month, BudgetScope.ForCategory(Category.TRANSPORT), Money(40_000)), Money(41_200)),
                    BudgetProgress(Budget(4, month, BudgetScope.ForCategory(Category.UTILITIES), Money(45_000)), Money(38_620)),
                    BudgetProgress(Budget(5, month, BudgetScope.ForCategory(Category.SHOPPING), Money(60_000)), Money(32_800)),
                ),
                overBudgetCount = 1,
                nearLimitCount = 1,
                onTrackCount = 2,
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun BudgetsScreenEmptyPreview() {
    CoinflowTheme {
        BudgetsScreen(uiState = BudgetsUiState(month = YearMonth.of(2026, 12), isLoading = false), onAction = {})
    }
}
