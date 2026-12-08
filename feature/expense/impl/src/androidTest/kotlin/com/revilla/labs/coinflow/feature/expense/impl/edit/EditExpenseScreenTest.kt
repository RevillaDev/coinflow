package com.revilla.labs.coinflow.feature.expense.impl.edit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EditExpenseScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<EditExpenseAction>()

    private val storedExpense = EditExpenseUiState(
        amount = "12.50",
        category = Category.TRANSPORT,
        paymentMethod = PaymentMethod.CARD,
        date = LocalDate.of(2026, 12, 3),
        isDateToday = false,
        note = "Taxi",
        isLoading = false,
    )

    @Test
    fun theStoredExpenseIsShownUnderItsTitle() {
        show(storedExpense)

        composeRule.onNodeWithText("Editar gasto").assertIsDisplayed()
        composeRule.onNodeWithText("12.50").assertIsDisplayed()
        composeRule.onNodeWithText("Taxi").assertIsDisplayed()
        composeRule.onNodeWithText("Transporte").assertIsSelected()
    }

    @Test
    fun typingAnAmountReportsIt() {
        show(storedExpense.copy(amount = ""))

        composeRule.onNode(hasSetTextAction() and hasContentDescription("Monto")).performTextInput("18")

        assertEquals(listOf(EditExpenseAction.AmountChanged("18")), actions)
    }

    @Test
    fun tappingSaveReportsIt() {
        show(storedExpense)

        composeRule.onNodeWithText("Guardar cambios").performClick()

        assertEquals(listOf(EditExpenseAction.SaveClicked), actions)
    }

    @Test
    fun tappingDeleteReportsIt() {
        show(storedExpense)

        composeRule.onNodeWithText("Eliminar gasto").performClick()

        assertEquals(listOf(EditExpenseAction.DeleteClicked), actions)
    }

    @Test
    fun confirmingTheDeletionReportsIt() {
        show(storedExpense.copy(isDeleteConfirmationVisible = true))

        composeRule.onNodeWithText("¿Eliminar este gasto?").assertIsDisplayed()
        composeRule.onNodeWithText("Eliminar").performClick()

        assertEquals(listOf(EditExpenseAction.DeleteConfirmed), actions)
    }

    @Test
    fun cancellingTheDeletionReportsIt() {
        show(storedExpense.copy(isDeleteConfirmationVisible = true))

        composeRule.onNodeWithText("Cancelar").performClick()

        assertEquals(listOf(EditExpenseAction.DeleteDismissed), actions)
    }

    @Test
    fun theFormIsHiddenWhileTheExpenseLoads() {
        show(EditExpenseUiState())

        composeRule.onNodeWithText("Editar gasto").assertIsDisplayed()
        composeRule.onNodeWithText("Guardar cambios").assertDoesNotExist()
    }

    @Test
    fun tappingBackReportsIt() {
        show(storedExpense)

        composeRule.onNodeWithContentDescription("Volver").performClick()

        assertEquals(listOf(EditExpenseAction.BackClicked), actions)
    }

    @Test
    fun theTitleIsAHeading() {
        show(storedExpense)

        composeRule.onNode(hasText("Editar gasto") and isHeading()).assertIsDisplayed()
    }

    private fun show(uiState: EditExpenseUiState) {
        composeRule.setContent {
            CoinflowTheme {
                EditExpenseScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }
}
