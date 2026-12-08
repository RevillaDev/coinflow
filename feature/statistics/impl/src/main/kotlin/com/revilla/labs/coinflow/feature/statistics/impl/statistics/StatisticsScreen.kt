package com.revilla.labs.coinflow.feature.statistics.impl.statistics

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.LiquidBottomBarDefaults
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.feature.statistics.impl.R
import com.revilla.labs.coinflow.feature.statistics.impl.domain.MonthComparison
import com.revilla.labs.coinflow.feature.statistics.impl.domain.StatisticsPeriod
import com.revilla.labs.coinflow.feature.statistics.impl.statistics.component.CategoryDonutCard
import com.revilla.labs.coinflow.feature.statistics.impl.statistics.component.MonthComparisonCard
import com.revilla.labs.coinflow.feature.statistics.impl.statistics.component.MonthlyTrendCard
import com.revilla.labs.coinflow.feature.statistics.impl.statistics.component.PeriodSelector
import com.revilla.labs.coinflow.feature.statistics.impl.statistics.component.StatisticsDimensions
import java.time.YearMonth

@Composable
fun StatisticsScreen(
    uiState: StatisticsUiState,
    onAction: (StatisticsAction) -> Unit,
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
                    .padding(horizontal = StatisticsDimensions.ScreenPadding)
                    .padding(top = 20.dp, bottom = LiquidBottomBarDefaults.ContentBottomPadding),
                verticalArrangement = Arrangement.spacedBy(StatisticsDimensions.SectionSpacing),
            ) {
                Text(
                    text = stringResource(R.string.statistics_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                PeriodSelector(
                    selected = uiState.period,
                    onPeriodSelected = { period -> onAction(StatisticsAction.PeriodSelected(period)) },
                )
                CategoryDonutCard(shares = uiState.categoryShares, total = uiState.total)
                MonthlyTrendCard(trend = uiState.monthlyTrend, average = uiState.monthlyAverage)
                uiState.monthComparison?.let { comparison -> MonthComparisonCard(comparison = comparison) }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun StatisticsScreenPreview() {
    CoinflowTheme {
        StatisticsScreen(
            uiState = StatisticsUiState(
                period = StatisticsPeriod.MONTH,
                total = Money(218_450),
                categoryShares = listOf(
                    CategoryShare(Category.FOOD, Money(74_273), 34),
                    CategoryShare(Category.TRANSPORT, Money(41_506), 19),
                    CategoryShare(Category.UTILITIES, Money(39_321), 18),
                    CategoryShare(Category.SHOPPING, Money(32_768), 15),
                    CategoryShare(Category.HEALTH, Money(17_476), 8),
                    CategoryShare(Category.LEISURE, Money(13_106), 6),
                ),
                monthlyTrend = listOf(241_000L, 205_000L, 263_000L, 229_000L, 248_000L, 218_450L).mapIndexed { index, amount ->
                    MonthSpending(YearMonth.of(2026, 7 + index), Money(amount))
                },
                monthlyAverage = Money(234_075),
                monthComparison = MonthComparison(YearMonth.of(2026, 11), changePercentage = -12, topCategory = Category.FOOD),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun StatisticsScreenEmptyPreview() {
    CoinflowTheme {
        StatisticsScreen(
            uiState = StatisticsUiState(
                monthlyTrend = (7..12).map { month -> MonthSpending(YearMonth.of(2026, month), Money.ZERO) },
                isLoading = false,
            ),
            onAction = {},
        )
    }
}
