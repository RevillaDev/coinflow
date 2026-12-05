package com.revilla.labs.coinflow.core.ui.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TransactionRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theNoteIsShownAsTheTitle() {
        showRow(expenseWith(note = "Mercado"))

        composeRule.onNodeWithText("Mercado").assertIsDisplayed()
    }

    @Test
    fun theCategoryIsShownAsTheTitleWhenThereIsNoNote() {
        showRow(expenseWith(note = ""))

        composeRule.onNodeWithText("Comida").assertIsDisplayed()
    }

    @Test
    fun theCategoryAndPaymentMethodAreShownAsDetails() {
        showRow(expenseWith(note = "Mercado"))

        composeRule.onNodeWithText("Comida · Yape / Plin").assertIsDisplayed()
    }

    @Test
    fun theAmountIsShownAsAnExpense() {
        showRow(expenseWith(note = "Mercado"))

        composeRule.onNodeWithText("\u2212S/ 21.00").assertIsDisplayed()
    }

    @Test
    fun clickingTheRowReportsTheClick() {
        var clicks = 0
        showRow(expenseWith(note = "Mercado"), onClick = { clicks++ })

        composeRule.onNodeWithText("Mercado").performClick()

        assertEquals(1, clicks)
    }

    private fun expenseWith(note: String) = Expense(
        id = 1,
        amount = Money(2_100),
        category = Category.FOOD,
        paymentMethod = PaymentMethod.MOBILE_WALLET,
        date = LocalDate.of(2026, 11, 22),
        note = note,
    )

    private fun showRow(expense: Expense, onClick: () -> Unit = {}) {
        composeRule.setContent {
            CoinflowTheme {
                TransactionRow(expense = expense, onClick = onClick)
            }
        }
    }
}
