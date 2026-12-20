package com.revilla.labs.coinflow

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import com.revilla.labs.coinflow.feature.budgets.api.AddBudgetKey
import com.revilla.labs.coinflow.feature.budgets.api.BudgetsKey
import com.revilla.labs.coinflow.feature.expense.api.AddExpenseKey
import com.revilla.labs.coinflow.feature.home.api.HomeKey
import com.revilla.labs.coinflow.feature.recurring.api.AddRecurringExpenseKey
import com.revilla.labs.coinflow.feature.statistics.api.StatisticsKey
import com.revilla.labs.coinflow.feature.transactions.api.TransactionsKey
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CoinflowAppTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val statisticsStandIn: EntryBuilder = { _ -> entry<StatisticsKey> { Text(STATISTICS) } }
    private val homeStandIn: EntryBuilder = { _ -> entry<HomeKey> { Text(HOME) } }
    private val transactionsStandIn: EntryBuilder = { _ -> entry<TransactionsKey> { Text(TRANSACTIONS) } }
    private val budgetsStandIn: EntryBuilder = { _ -> entry<BudgetsKey> { Text(BUDGETS) } }
    private val newBudgetStandIn: EntryBuilder = { _ -> entry<AddBudgetKey> { Text(NEW_BUDGET) } }
    private val newExpenseStandIn: EntryBuilder = { _ -> entry<AddExpenseKey> { Text(NEW_EXPENSE) } }
    private val newRecurringExpenseStandIn: EntryBuilder = { _ ->
        entry<AddRecurringExpenseKey> { Text(NEW_RECURRING_EXPENSE) }
    }

    @Before
    fun showApp() {
        composeRule.setContent {
            CoinflowTheme {
                CoinflowApp(
                    entryBuilders = setOf(
                        statisticsStandIn,
                        homeStandIn,
                        transactionsStandIn,
                        budgetsStandIn,
                        newBudgetStandIn,
                        newExpenseStandIn,
                        newRecurringExpenseStandIn,
                    ),
                )
            }
        }
    }

    @Test
    fun startsOnHomeWithTheHomeTabSelected() {
        composeRule.onNodeWithText(HOME).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(HOME).assertIsSelected()
    }

    @Test
    fun tappingATabShowsItsScreenAndSelectsIt() {
        composeRule.onNodeWithContentDescription(STATISTICS).performClick()

        composeRule.onNodeWithText(STATISTICS).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(STATISTICS).assertIsSelected()
        composeRule.onNodeWithContentDescription(HOME).assertIsNotSelected()
    }

    @Test
    fun goingBackFromATabReturnsHome() {
        composeRule.onNodeWithContentDescription(TRANSACTIONS).performClick()

        Espresso.pressBack()

        composeRule.onNodeWithText(HOME).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(HOME).assertIsSelected()
    }

    @Test
    fun newExpenseQuickActionOpensNewExpenseWithoutTheBottomBar() {
        composeRule.onNodeWithContentDescription(EXPAND_MENU).performClick()

        composeRule.onNodeWithText(NEW_EXPENSE).performClick()

        composeRule.onNodeWithText(NEW_EXPENSE).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(HOME).assertDoesNotExist()
    }

    @Test
    fun budgetQuickActionOpensNewBudget() {
        composeRule.onNodeWithContentDescription(EXPAND_MENU).performClick()

        composeRule.onNodeWithText(BUDGET_QUICK_ACTION).performClick()

        composeRule.onNodeWithText(NEW_BUDGET).assertIsDisplayed()
    }

    @Test
    fun recurringExpenseQuickActionOpensNewRecurringExpense() {
        composeRule.onNodeWithContentDescription(EXPAND_MENU).performClick()

        composeRule.onNodeWithText(RECURRING_QUICK_ACTION).performClick()

        composeRule.onNodeWithText(NEW_RECURRING_EXPENSE).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(HOME).assertDoesNotExist()
    }

    @Test
    fun goingBackFromAQuickActionReturnsToTheTabItCameFromWithTheMenuClosed() {
        composeRule.onNodeWithContentDescription(BUDGETS).performClick()
        composeRule.onNodeWithContentDescription(EXPAND_MENU).performClick()
        composeRule.onNodeWithText(NEW_EXPENSE).performClick()

        Espresso.pressBack()

        composeRule.onNodeWithText(BUDGETS).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(BUDGETS).assertIsSelected()
        composeRule.onNodeWithContentDescription(EXPAND_MENU).assertIsDisplayed()
    }

    @Test
    fun goingBackWithTheMenuOpenClosesTheMenuFirst() {
        composeRule.onNodeWithContentDescription(TRANSACTIONS).performClick()
        composeRule.onNodeWithContentDescription(EXPAND_MENU).performClick()

        Espresso.pressBack()

        composeRule.onNodeWithContentDescription(EXPAND_MENU).assertIsDisplayed()
        composeRule.onNodeWithText(TRANSACTIONS).assertIsDisplayed()
    }

    private companion object {
        const val HOME = "Inicio"
        const val TRANSACTIONS = "Movimientos"
        const val STATISTICS = "Estadísticas"
        const val BUDGETS = "Presupuestos"
        const val EXPAND_MENU = "Abrir accesos rápidos"
        const val NEW_EXPENSE = "Nuevo gasto"
        const val BUDGET_QUICK_ACTION = "Presupuesto"
        const val NEW_BUDGET = "Nuevo presupuesto"
        const val RECURRING_QUICK_ACTION = "Gasto fijo"
        const val NEW_RECURRING_EXPENSE = "Nuevo gasto fijo"
    }
}
