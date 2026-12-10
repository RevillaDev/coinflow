package com.revilla.labs.coinflow.feature.statistics.impl.statistics

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.feature.statistics.impl.domain.MonthComparison
import com.revilla.labs.coinflow.feature.statistics.impl.domain.StatisticsPeriod
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StatisticsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<StatisticsAction>()

    private val statistics = StatisticsUiState(
        period = StatisticsPeriod.MONTH,
        total = Money(218_450),
        categoryShares = listOf(
            CategoryShare(Category.FOOD, Money(74_273), 34),
            CategoryShare(Category.TRANSPORT, Money(41_506), 19),
        ),
        monthlyTrend = listOf(
            MonthSpending(YearMonth.of(2026, 7), Money(241_000)),
            MonthSpending(YearMonth.of(2026, 8), Money(205_000)),
            MonthSpending(YearMonth.of(2026, 9), Money(263_000)),
            MonthSpending(YearMonth.of(2026, 10), Money(229_000)),
            MonthSpending(YearMonth.of(2026, 11), Money(270_000)),
            MonthSpending(YearMonth.of(2026, 12), Money(218_450)),
        ),
        monthlyAverage = Money(237_741),
        monthComparison = MonthComparison(YearMonth.of(2026, 11), changePercentage = -19, topCategory = Category.FOOD),
        isLoading = false,
    )

    @Test
    fun tappingAPeriodReportsIt() {
        show(statistics)

        composeRule.onNodeWithText("Semana").performClick()

        assertEquals(listOf(StatisticsAction.PeriodSelected(StatisticsPeriod.WEEK)), actions)
    }

    @Test
    fun theChosenPeriodIsSelected() {
        show(statistics.copy(period = StatisticsPeriod.YEAR))

        composeRule.onNodeWithText("Año").assertIsSelected()
    }

    @Test
    fun theDonutShowsTheTotalAndTheLegend() {
        show(statistics)

        composeRule.onNodeWithText("S/ 2,184").assertIsDisplayed()
        composeRule.onNodeWithText("Comida").assertIsDisplayed()
        composeRule.onNodeWithText("34%").assertIsDisplayed()
    }

    @Test
    fun theDonutDescribesItsSharesForScreenReaders() {
        show(statistics)

        composeRule.onNodeWithContentDescription("Gráfico de dona: Comida 34%, Transporte 19%").assertIsDisplayed()
    }

    @Test
    fun theTrendShowsTheMonthsAndTheAverage() {
        show(statistics)

        composeRule.onNodeWithText("Promedio S/ 2,377.41").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Jul").assertIsDisplayed()
        composeRule.onNodeWithText("2,700").assertIsDisplayed()
    }

    @Test
    fun theTrendDescribesTheMonthsForScreenReaders() {
        show(statistics)

        composeRule.onNodeWithContentDescription("diciembre S/ 2,184.50", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun spendingLessThanLastMonthIsHighlighted() {
        show(statistics)

        composeRule.onNodeWithText("19% menos que en noviembre.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Comida es tu mayor gasto este mes.").assertIsDisplayed()
    }

    @Test
    fun spendingMoreThanLastMonthIsHighlighted() {
        show(statistics.copy(monthComparison = MonthComparison(YearMonth.of(2026, 11), changePercentage = 5, topCategory = Category.FOOD)))

        composeRule.onNodeWithText("5% más que en noviembre.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun withoutAComparisonThereIsNoInsight() {
        show(statistics.copy(monthComparison = null))

        composeRule.onNodeWithText("Promedio S/ 2,377.41").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("que en noviembre", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("mayor gasto", substring = true).assertDoesNotExist()
    }

    @Test
    fun aPeriodWithoutSpendingSaysSo() {
        show(statistics.copy(total = Money.ZERO, categoryShares = emptyList()))

        composeRule.onNodeWithText("Aún no hay gastos en este periodo").assertIsDisplayed()
    }

    @Test
    fun aPeriodWithoutSpendingSuggestsAnotherPeriod() {
        show(statistics.copy(total = Money.ZERO, categoryShares = emptyList()))

        composeRule.onNode(hasText("Aún no hay gastos en este periodo") and hasText("Elige otro periodo o registra un gasto.")).assertIsDisplayed()
    }

    @Test
    fun theTitleAndTheChartsAreHeadings() {
        show(statistics)

        composeRule.onNode(hasText("Estadísticas") and isHeading()).assertIsDisplayed()
        composeRule.onNode(hasText("Gasto por categoría") and isHeading()).performScrollTo().assertIsDisplayed()
        composeRule.onNode(hasText("Últimos 6 meses") and isHeading()).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun theComparisonUsesTheSecondarySize() {
        show(statistics)

        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("19% menos que en noviembre."))
        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("Comida es tu mayor gasto este mes."))
    }

    @Test
    fun theDonutTotalUsesTheDesignSize() {
        show(statistics)

        assertEquals(DONUT_TOTAL_SIZE, fontSizeOf("S/ 2,184"))
    }

    private fun fontSizeOf(text: String): TextUnit {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.first().layoutInput.style.fontSize
    }

    private fun show(uiState: StatisticsUiState) {
        composeRule.setContent {
            CoinflowTheme {
                StatisticsScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }

    private companion object {
        val DONUT_TOTAL_SIZE = 17.sp
        val SECONDARY_TEXT_SIZE = 13.sp
    }
}
