package com.revilla.labs.coinflow.feature.home.impl.home

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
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
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val december = YearMonth.of(2026, 12)
    private val actions = mutableListOf<HomeAction>()

    private val taxi = Expense(
        id = 7,
        amount = Money(1_200),
        category = Category.TRANSPORT,
        paymentMethod = PaymentMethod.CARD,
        date = LocalDate.of(2026, 12, 4),
        note = "Taxi",
    )

    private val month = HomeUiState(
        selectedMonth = december,
        currentMonth = december,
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
        ),
        latestExpenses = listOf(taxi),
        isLoading = false,
    )

    @Test
    fun theSelectedMonthIsShown() {
        show(month)

        composeRule.onNodeWithText("Diciembre 2026").assertIsDisplayed()
    }

    @Test
    fun tappingTheMonthSelectorReportsIt() {
        show(month)

        composeRule.onNodeWithContentDescription("Cambiar mes").performClick()

        assertEquals(listOf(HomeAction.MonthSelectorClicked), actions)
    }

    @Test
    fun spentAgainstTheBudgetIsShown() {
        show(month)

        composeRule.onNodeWithText("S/ 2,184.50").assertIsDisplayed()
        composeRule.onNodeWithText("de S/ 3,000.00 presupuestados").assertIsDisplayed()
        composeRule.onNodeWithText("Te quedan S/ 815.50").assertIsDisplayed()
        composeRule.onNodeWithText("Quedan 8 días").assertIsDisplayed()
    }

    @Test
    fun aMonthWithoutBudgetSaysSo() {
        show(month.copy(budget = null, remaining = null, budgetProgress = 0f))

        composeRule.onNodeWithText("Sin presupuesto general este mes").assertIsDisplayed()
    }

    @Test
    fun goingOverTheBudgetShowsTheExcess() {
        show(month.copy(spent = Money(305_000), remaining = Money(-5_000), budgetProgress = 1.02f))

        composeRule.onNodeWithText("Te pasaste por S/ 50.00").assertIsDisplayed()
    }

    @Test
    fun aPastMonthIsShownAsClosed() {
        show(month.copy(selectedMonth = YearMonth.of(2026, 11), daysLeft = 0))

        composeRule.onNodeWithText("Mes cerrado").assertIsDisplayed()
    }

    @Test
    fun todayAndTheDailyAverageAreShown() {
        show(month)

        composeRule.onNodeWithText("S/ 48.00").assertIsDisplayed()
        composeRule.onNodeWithText("S/ 99.30").assertIsDisplayed()
    }

    @Test
    fun categoriesAreShownWithTheirPercentage() {
        show(month)

        composeRule.onNodeWithText("Comida · 34%").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Transporte · 19%").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun tappingSeeDetailReportsIt() {
        show(month)

        composeRule.onNodeWithText("Ver detalle").performScrollTo().performClick()

        assertEquals(listOf(HomeAction.SeeCategoryDetailClicked), actions)
    }

    @Test
    fun tappingALatestTransactionReportsIt() {
        show(month)

        composeRule.onNodeWithText("Taxi").performScrollTo().performClick()

        assertEquals(listOf(HomeAction.TransactionClicked(expenseId = 7)), actions)
    }

    @Test
    fun tappingSettingsReportsIt() {
        show(month)

        composeRule.onNodeWithContentDescription("Ajustes").performClick()

        assertEquals(listOf(HomeAction.SettingsClicked), actions)
    }

    @Test
    fun tappingSeeAllReportsIt() {
        show(month)

        composeRule.onNodeWithText("Ver todo").performScrollTo().performClick()

        assertEquals(listOf(HomeAction.SeeAllTransactionsClicked), actions)
    }

    @Test
    fun anEmptyMonthSaysThereAreNoExpenses() {
        show(month.copy(spent = Money.ZERO, categoryShares = emptyList(), latestExpenses = emptyList()))

        composeRule.onNodeWithText("Aún no hay gastos este mes").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun anEmptyMonthSuggestsAddingAnExpense() {
        show(month.copy(spent = Money.ZERO, categoryShares = emptyList(), latestExpenses = emptyList()))

        composeRule.onNode(hasText("Aún no hay gastos este mes") and hasText("Toca + y elige Nuevo gasto para registrar uno.")).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun choosingAMonthInThePickerReportsIt() {
        show(month.copy(isMonthPickerVisible = true))

        composeRule.onNodeWithText("Nov").performClick()

        assertEquals(listOf(HomeAction.MonthSelected(YearMonth.of(2026, 11))), actions)
    }

    @Test
    fun thePickerCannotGoPastTheCurrentYear() {
        show(month.copy(isMonthPickerVisible = true))

        composeRule.onNodeWithContentDescription("Año siguiente").assertIsNotEnabled()
    }

    @Test
    fun cancellingThePickerReportsIt() {
        show(month.copy(isMonthPickerVisible = true))

        composeRule.onNodeWithText("Cancelar").performClick()

        assertEquals(listOf(HomeAction.MonthPickerDismissed), actions)
    }

    @Test
    fun theMonthAndItsSectionsAreHeadings() {
        show(month)

        composeRule.onNode(hasText("Diciembre 2026") and isHeading()).assertIsDisplayed()
        composeRule.onNode(hasText("Por categoría") and isHeading()).performScrollTo().assertIsDisplayed()
        composeRule.onNode(hasText("Últimos movimientos") and isHeading()).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun theMonthSummaryLabelUsesTheSecondarySize() {
        show(month)

        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("Resumen del mes"))
    }

    @Test
    fun theDailyStatsUseTheDesignSize() {
        show(month)

        assertEquals(DAILY_STAT_SIZE, fontSizeOf("S/ 48.00"))
        assertEquals(DAILY_STAT_SIZE, fontSizeOf("S/ 99.30"))
    }

    private fun fontSizeOf(text: String): TextUnit {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.first().layoutInput.style.fontSize
    }

    private fun show(uiState: HomeUiState) {
        composeRule.setContent {
            CoinflowTheme {
                HomeScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }

    private companion object {
        val DAILY_STAT_SIZE = 20.sp
        val SECONDARY_TEXT_SIZE = 13.sp
    }
}
