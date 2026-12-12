package com.revilla.labs.coinflow.feature.budgets.impl.budgets

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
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
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetProgress
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BudgetsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val december = YearMonth.of(2026, 12)
    private val actions = mutableListOf<BudgetsAction>()

    private val budgets = BudgetsUiState(
        month = december,
        overall = progress(id = 1, scope = BudgetScope.Overall, spent = 218_450, limit = 300_000),
        categoryBudgets = listOf(
            progress(id = 2, scope = BudgetScope.ForCategory(Category.FOOD), spent = 74_230, limit = 90_000),
            progress(id = 3, scope = BudgetScope.ForCategory(Category.TRANSPORT), spent = 41_200, limit = 40_000),
            progress(id = 4, scope = BudgetScope.ForCategory(Category.UTILITIES), spent = 38_620, limit = 45_000),
        ),
        overBudgetCount = 1,
        nearLimitCount = 1,
        onTrackCount = 4,
        isLoading = false,
    )

    @Test
    fun tappingAddReportsIt() {
        show(budgets)

        composeRule.onNodeWithContentDescription("Nuevo presupuesto").performClick()

        assertEquals(listOf(BudgetsAction.AddBudgetClicked), actions)
    }

    @Test
    fun theOverallBudgetShowsTheMonthTheShareUsedAndTheAmounts() {
        show(budgets)

        composeRule.onNodeWithText("Diciembre · total").assertIsDisplayed()
        composeRule.onNodeWithText("73% usado").assertIsDisplayed()
        composeRule.onNodeWithText("S/ 2,184.50").assertIsDisplayed()
        composeRule.onNodeWithText("de S/ 3,000.00").assertIsDisplayed()
    }

    @Test
    fun tappingTheOverallBudgetReportsIt() {
        show(budgets)

        composeRule.onNodeWithText("73% usado").performClick()

        assertEquals(listOf(BudgetsAction.BudgetClicked(budgetId = 1)), actions)
    }

    @Test
    fun withoutAnOverallBudgetTappingTheCardAddsOne() {
        show(budgets.copy(overall = null))

        composeRule.onNodeWithText("Sin presupuesto general").performClick()

        assertEquals(listOf(BudgetsAction.AddBudgetClicked), actions)
    }

    @Test
    fun theStatusChipsCountTheCategoryBudgets() {
        show(budgets)

        composeRule.onNodeWithText("1 excedido").assertIsDisplayed()
        composeRule.onNodeWithText("1 cerca del límite").assertIsDisplayed()
        composeRule.onNodeWithText("4 en orden").assertIsDisplayed()
    }

    @Test
    fun aCategoryBudgetOnTrackShowsWhatIsLeft() {
        show(budgets)

        composeRule.onNodeWithText("Comida").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("S/ 742.30 / S/ 900.00").assertIsDisplayed()
        composeRule.onNodeWithText("Quedan S/ 157.70").assertIsDisplayed()
    }

    @Test
    fun aCategoryBudgetOverItsLimitShowsTheExcess() {
        show(budgets)

        composeRule.onNodeWithText("Excedido por S/ 12.00").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aCategoryBudgetNearItsLimitShowsWhatIsLeft() {
        show(budgets)

        composeRule.onNodeWithText("Casi al límite: S/ 63.80").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun tappingACategoryBudgetReportsIt() {
        show(budgets)

        composeRule.onNodeWithText("Transporte").performScrollTo().performClick()

        assertEquals(listOf(BudgetsAction.BudgetClicked(budgetId = 3)), actions)
    }

    @Test
    fun withoutCategoryBudgetsItSaysSo() {
        show(budgets.copy(categoryBudgets = emptyList(), overBudgetCount = 0, nearLimitCount = 0, onTrackCount = 0))

        composeRule.onNodeWithText("Aún no tienes presupuestos por categoría").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun withoutCategoryBudgetsItSuggestsAddingOne() {
        show(budgets.copy(categoryBudgets = emptyList(), overBudgetCount = 0, nearLimitCount = 0, onTrackCount = 0))

        composeRule.onNode(hasText("Aún no tienes presupuestos por categoría") and hasText("Toca + para crear uno.")).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun theTitleIsAHeading() {
        show(budgets)

        composeRule.onNode(hasText("Presupuestos") and isHeading()).assertIsDisplayed()
    }

    @Test
    fun theOverallBudgetDetailsUseTheSecondarySize() {
        show(budgets)

        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("Diciembre · total"))
        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("73% usado"))
        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("de S/ 3,000.00"))
    }

    @Test
    fun theOverallAmountUsesTheDesignSize() {
        show(budgets)

        assertEquals(OVERALL_AMOUNT_SIZE, fontSizeOf("S/ 2,184.50"))
    }

    @Test
    fun aCategoryBudgetNameUsesTheListSize() {
        show(budgets)

        assertEquals(LIST_TEXT_SIZE, fontSizeOf("Comida"))
    }

    private fun fontSizeOf(text: String): TextUnit {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.first().layoutInput.style.fontSize
    }

    private fun show(uiState: BudgetsUiState) {
        composeRule.setContent {
            CoinflowTheme {
                BudgetsScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }

    private fun progress(id: Long, scope: BudgetScope, spent: Long, limit: Long) =
        BudgetProgress(Budget(id = id, month = december, scope = scope, limit = Money(limit)), Money(spent))

    private companion object {
        val OVERALL_AMOUNT_SIZE = 26.sp
        val LIST_TEXT_SIZE = 14.sp
        val SECONDARY_TEXT_SIZE = 13.sp
    }
}
