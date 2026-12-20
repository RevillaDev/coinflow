package com.revilla.labs.coinflow.feature.recurring.impl.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.model.RecurringExpense
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecurringExpensesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<RecurringExpensesAction>()

    private val streaming = RecurringExpense(
        id = 1,
        name = "Streaming",
        amount = Money(4_490),
        category = Category.LEISURE,
        paymentMethod = PaymentMethod.CARD,
        dayOfMonth = 10,
        startMonth = YearMonth.of(2026, 10),
        lastRegisteredMonth = YearMonth.of(2026, 11),
        isPaused = false,
    )

    private val rent = streaming.copy(
        id = 2,
        name = "Alquiler",
        amount = Money(120_000),
        category = Category.UTILITIES,
        dayOfMonth = 1,
        lastRegisteredMonth = YearMonth.of(2026, 12),
    )

    private val schoolFare = streaming.copy(
        id = 3,
        name = "Pasaje escolar",
        amount = Money(8_000),
        category = Category.TRANSPORT,
        dayOfMonth = 3,
        isPaused = true,
    )

    private val list = RecurringExpensesUiState(
        today = LocalDate.of(2026, 12, 7),
        monthlyTotal = Money(124_490),
        activeCount = 2,
        daysUntilNextCharge = 3,
        recurringExpenses = listOf(streaming, rent, schoolFare),
        isLoading = false,
    )

    private val empty = RecurringExpensesUiState(today = LocalDate.of(2026, 12, 7), isLoading = false)

    @Test
    fun theTitleIsAHeading() {
        show(list)

        composeRule.onNode(hasText("Gastos fijos") and isHeading()).assertIsDisplayed()
    }

    @Test
    fun theCardShowsTheMonthlyTotalAndWhenTheNextOneIsDue() {
        show(list)

        composeRule.onNodeWithText("Gastos fijos al mes").assertIsDisplayed()
        composeRule.onNodeWithText("S/ 1,244.90").assertIsDisplayed()
        composeRule.onNodeWithText("2 activos · el próximo vence en 3 días").assertIsDisplayed()
    }

    @Test
    fun aChargeDueTomorrowSaysSo() {
        show(list.copy(activeCount = 1, daysUntilNextCharge = 1))

        composeRule.onNodeWithText("1 activo · el próximo vence mañana").assertIsDisplayed()
    }

    @Test
    fun aChargeDueTodaySaysSo() {
        show(list.copy(daysUntilNextCharge = 0))

        composeRule.onNodeWithText("2 activos · el próximo vence hoy").assertIsDisplayed()
    }

    @Test
    fun withOnlyPausedRecurringExpensesNoneIsActive() {
        show(
            list.copy(
                monthlyTotal = Money.ZERO,
                activeCount = 0,
                daysUntilNextCharge = null,
                recurringExpenses = listOf(schoolFare),
            ),
        )

        composeRule.onNodeWithText("Ningún gasto fijo activo").assertIsDisplayed()
    }

    @Test
    fun theUpcomingChargesShowToday() {
        show(list)

        composeRule.onNodeWithText("Próximos cobros").assertIsDisplayed()
        composeRule.onNodeWithText("Hoy, 7 dic").assertIsDisplayed()
    }

    @Test
    fun eachRowShowsItsDayAmountAndNextCharge() {
        show(list)

        composeRule.onNodeWithText("Streaming").assertIsDisplayed()
        composeRule.onNodeWithText("Mensual · día 10").assertIsDisplayed()
        composeRule.onNodeWithText("S/ 44.90").assertIsDisplayed()
        composeRule.onNodeWithText("10 dic").assertIsDisplayed()
        composeRule.onNodeWithText("1 ene").assertIsDisplayed()
    }

    @Test
    fun aPausedRowSaysSo() {
        show(list)

        composeRule.onNodeWithText("Pasaje escolar").assertIsDisplayed()
        composeRule.onNodeWithText("Pausado").assertIsDisplayed()
    }

    @Test
    fun tappingARowReportsIt() {
        show(list)

        composeRule.onNodeWithText("Streaming").performClick()

        assertEquals(listOf(RecurringExpensesAction.RecurringExpenseClicked(recurringExpenseId = 1)), actions)
    }

    @Test
    fun tappingAddReportsIt() {
        show(list)

        composeRule.onNodeWithContentDescription("Nuevo gasto fijo").performClick()

        assertEquals(listOf(RecurringExpensesAction.AddClicked), actions)
    }

    @Test
    fun tappingBackReportsIt() {
        show(list)

        composeRule.onNodeWithContentDescription("Volver").performClick()

        assertEquals(listOf(RecurringExpensesAction.BackClicked), actions)
    }

    @Test
    fun theNoteExplainsHowChargesAreRegistered() {
        show(list)

        composeRule.onNodeWithText(
            "Cada gasto fijo se registra solo en Movimientos el día que vence. Toca uno para editarlo o pausarlo.",
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun withoutRecurringExpensesTheEmptyStateInvitesToAddOne() {
        show(empty)

        composeRule.onNodeWithText("S/ 0.00").assertIsDisplayed()
        composeRule.onNodeWithText("Aún no tienes gastos fijos").assertIsDisplayed()
        composeRule.onNodeWithText("Agrega tu primer gasto fijo").assertIsDisplayed()
        composeRule.onNodeWithText("Próximos cobros").assertDoesNotExist()
    }

    @Test
    fun tappingTheEmptyStateButtonReportsAdd() {
        show(empty)

        composeRule.onNodeWithText("Nuevo gasto fijo").performClick()

        assertEquals(listOf(RecurringExpensesAction.AddClicked), actions)
    }

    private fun show(uiState: RecurringExpensesUiState) {
        composeRule.setContent {
            CoinflowTheme {
                RecurringExpensesScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }
}
