package com.revilla.labs.coinflow.feature.transactions.impl.transactions

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.feature.transactions.impl.domain.TransactionDay
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TransactionsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val today = LocalDate.of(2026, 12, 5)
    private val actions = mutableListOf<TransactionsAction>()

    private val history = TransactionsUiState(
        days = listOf(
            TransactionDay(
                date = today,
                total = Money(2_700),
                expenses = listOf(
                    expense(id = 2, amount = 1_500, note = "Menú del día", category = Category.FOOD, date = today),
                    expense(id = 1, amount = 1_200, note = "Taxi", category = Category.TRANSPORT, date = today),
                ),
            ),
            TransactionDay(
                date = today.minusDays(1),
                total = Money(350),
                expenses = listOf(
                    expense(id = 4, amount = 200, note = "Pan", category = Category.FOOD, date = today.minusDays(1)),
                    expense(id = 3, amount = 150, note = "Pasaje", category = Category.TRANSPORT, date = today.minusDays(1)),
                ),
            ),
        ),
        count = 4,
        total = Money(3_050),
        today = today,
        isLoading = false,
    )

    @Test
    fun typingASearchReportsIt() {
        show(history)

        composeRule.onNode(hasSetTextAction() and hasContentDescription(SEARCH)).performTextInput("taxi")

        assertEquals(listOf(TransactionsAction.QueryChanged("taxi")), actions)
    }

    @Test
    fun theSearchTextIsShown() {
        show(history.copy(query = "taxi"))

        composeRule.onNodeWithText("taxi").assertIsDisplayed()
    }

    @Test
    fun tappingACategoryReportsIt() {
        show(history)

        composeRule.onNodeWithText("Salud").performScrollTo().performClick()

        assertEquals(listOf(TransactionsAction.CategorySelected(Category.HEALTH)), actions)
    }

    @Test
    fun tappingAllReportsNoCategory() {
        show(history.copy(selectedCategory = Category.FOOD))

        composeRule.onNodeWithText("Todos").performClick()

        assertEquals(listOf(TransactionsAction.CategorySelected(null)), actions)
    }

    @Test
    fun theChosenCategoryIsSelected() {
        show(history.copy(selectedCategory = Category.HEALTH))

        composeRule.onNodeWithText("Salud").assertIsSelected()
    }

    @Test
    fun theCountAndTotalAreShown() {
        show(history)

        composeRule.onNodeWithText("4 movimientos").assertIsDisplayed()
        composeRule.onNodeWithText("−S/ 30.50").assertIsDisplayed()
    }

    @Test
    fun todayAndYesterdayAreNamed() {
        show(history)

        composeRule.onNodeWithText("Hoy", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Ayer", substring = true).assertIsDisplayed()
    }

    @Test
    fun eachDayShowsItsTotal() {
        show(history)

        composeRule.onNodeWithText("−S/ 27.00").assertIsDisplayed()
        composeRule.onNodeWithText("−S/ 3.50").assertIsDisplayed()
    }

    @Test
    fun tappingAnExpenseReportsIt() {
        show(history)

        composeRule.onNodeWithText("Taxi").performClick()

        assertEquals(listOf(TransactionsAction.TransactionClicked(expenseId = 1)), actions)
    }

    @Test
    fun aSearchWithoutResultsSaysSo() {
        show(history.copy(query = "cine", days = emptyList(), count = 0, total = Money.ZERO))

        composeRule.onNodeWithText("No hay gastos que coincidan").assertIsDisplayed()
    }

    @Test
    fun aSearchWithoutResultsSuggestsAnotherSearch() {
        show(history.copy(query = "cine", days = emptyList(), count = 0, total = Money.ZERO))

        composeRule.onNode(hasText("No hay gastos que coincidan") and hasText("Prueba con otra palabra o categoría.")).assertIsDisplayed()
    }

    @Test
    fun anEmptyHistorySaysThereAreNoExpensesYet() {
        show(history.copy(days = emptyList(), count = 0, total = Money.ZERO))

        composeRule.onNodeWithText("Aún no registras gastos").assertIsDisplayed()
    }

    @Test
    fun anEmptyHistorySuggestsAddingAnExpense() {
        show(history.copy(days = emptyList(), count = 0, total = Money.ZERO))

        composeRule.onNode(hasText("Aún no registras gastos") and hasText("Toca + y elige Nuevo gasto para registrar el primero.")).assertIsDisplayed()
    }

    @Test
    fun theTitleIsAHeading() {
        show(history)

        composeRule.onNode(hasText("Movimientos") and isHeading()).assertIsDisplayed()
    }

    @Test
    fun theCountAndTotalUseTheSecondarySize() {
        show(history)

        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("4 movimientos"))
        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("−S/ 30.50"))
    }

    private fun fontSizeOf(text: String): TextUnit {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.first().layoutInput.style.fontSize
    }

    private fun show(uiState: TransactionsUiState) {
        composeRule.setContent {
            CoinflowTheme {
                TransactionsScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }

    private fun expense(id: Long, amount: Long, note: String, category: Category, date: LocalDate) =
        Expense(id, Money(amount), category, PaymentMethod.CARD, date, note)

    private companion object {
        val SECONDARY_TEXT_SIZE = 13.sp
        const val SEARCH = "Buscar movimientos"
    }
}
