package com.revilla.labs.coinflow.feature.home.impl.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.LiquidBottomBarDefaults
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.feature.home.impl.R
import com.revilla.labs.coinflow.feature.home.impl.home.component.CategoryBreakdownCard
import com.revilla.labs.coinflow.feature.home.impl.home.component.DailyStatCard
import com.revilla.labs.coinflow.feature.home.impl.home.component.HomeDimensions
import com.revilla.labs.coinflow.feature.home.impl.home.component.HomeHeader
import com.revilla.labs.coinflow.feature.home.impl.home.component.LatestTransactionsSection
import com.revilla.labs.coinflow.feature.home.impl.home.component.MonthPickerDialog
import com.revilla.labs.coinflow.feature.home.impl.home.component.MonthSummaryCard
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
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
                    .padding(horizontal = HomeDimensions.ScreenPadding)
                    .padding(top = 20.dp, bottom = LiquidBottomBarDefaults.ContentBottomPadding),
                verticalArrangement = Arrangement.spacedBy(HomeDimensions.SectionSpacing),
            ) {
                HomeHeader(
                    month = uiState.selectedMonth,
                    onMonthSelectorClick = { onAction(HomeAction.MonthSelectorClicked) },
                    onSettingsClick = { onAction(HomeAction.SettingsClicked) },
                )
                MonthSummaryCard(
                    spent = uiState.spent,
                    budget = uiState.budget,
                    remaining = uiState.remaining,
                    budgetProgress = uiState.budgetProgress,
                    daysLeft = uiState.daysLeft,
                    isMonthClosed = uiState.selectedMonth.isBefore(uiState.currentMonth),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DailyStatCard(
                        label = stringResource(R.string.home_today),
                        amount = uiState.spentToday,
                        modifier = Modifier.weight(1f),
                    )
                    DailyStatCard(
                        label = stringResource(R.string.home_daily_average),
                        amount = uiState.dailyAverage,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (uiState.categoryShares.isNotEmpty()) {
                    CategoryBreakdownCard(
                        shares = uiState.categoryShares,
                        onSeeDetail = { onAction(HomeAction.SeeCategoryDetailClicked) },
                    )
                }
                LatestTransactionsSection(
                    expenses = uiState.latestExpenses,
                    onSeeAll = { onAction(HomeAction.SeeAllTransactionsClicked) },
                    onTransactionClick = { expenseId -> onAction(HomeAction.TransactionClicked(expenseId)) },
                )
            }
        }
    }
    if (uiState.isMonthPickerVisible) {
        MonthPickerDialog(
            selectedMonth = uiState.selectedMonth,
            currentMonth = uiState.currentMonth,
            onMonthSelected = { month -> onAction(HomeAction.MonthSelected(month)) },
            onDismiss = { onAction(HomeAction.MonthPickerDismissed) },
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    CoinflowTheme {
        HomeScreen(
            uiState = HomeUiState(
                selectedMonth = YearMonth.of(2026, 12),
                currentMonth = YearMonth.of(2026, 12),
                spent = Money(218_450),
                budget = Money(300_000),
                remaining = Money(81_550),
                budgetProgress = 0.73f,
                daysLeft = 8,
                spentToday = Money(4_800),
                dailyAverage = Money(9_930),
                categoryShares = listOf(
                    CategoryShare(Category.FOOD, Money(74_273), 34),
                    CategoryShare(Category.TRANSPORT, Money(41_506), 19),
                    CategoryShare(Category.UTILITIES, Money(39_321), 18),
                    CategoryShare(Category.SHOPPING, Money(32_768), 15),
                ),
                latestExpenses = listOf(
                    Expense(1, Money(2_100), Category.SHOPPING, PaymentMethod.MOBILE_WALLET, LocalDate.of(2026, 12, 5), "Mercado"),
                    Expense(2, Money(1_500), Category.FOOD, PaymentMethod.CASH, LocalDate.of(2026, 12, 5), "Menú del día"),
                    Expense(3, Money(1_200), Category.TRANSPORT, PaymentMethod.CARD, LocalDate.of(2026, 12, 4), "Taxi"),
                ),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenEmptyMonthPreview() {
    CoinflowTheme {
        HomeScreen(
            uiState = HomeUiState(
                selectedMonth = YearMonth.of(2026, 12),
                currentMonth = YearMonth.of(2026, 12),
                daysLeft = 26,
                isLoading = false,
            ),
            onAction = {},
        )
    }
}
