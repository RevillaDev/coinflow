package com.revilla.labs.coinflow.feature.expense.impl.add

import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getAlignmentLinePosition
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.feature.expense.impl.R
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AddExpenseScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val today = LocalDate.of(2026, 12, 5)
    private val emptyForm = AddExpenseUiState(date = today, isDateToday = true)
    private val actions = mutableListOf<AddExpenseAction>()

    @Test
    fun typingAnAmountReportsIt() {
        show(emptyForm)

        composeRule.onNode(hasSetTextAction() and hasContentDescription(AMOUNT)).performTextInput("35.9")

        assertEquals(listOf(AddExpenseAction.AmountChanged("35.9")), actions)
    }

    @Test
    fun theTypedAmountIsShown() {
        show(emptyForm.copy(amount = "35.90"))

        composeRule.onNodeWithText("35.90").assertIsDisplayed()
    }

    @Test
    fun theAmountRowIsCenteredInItsCard() {
        show(emptyForm.copy(amount = "35.90"))

        val label = composeRule.onNodeWithText(AMOUNT).getUnclippedBoundsInRoot()
        val symbol = composeRule.onNodeWithText(CURRENCY).getUnclippedBoundsInRoot()
        val field = amountField().getUnclippedBoundsInRoot()

        assertEquals(
            ((label.left + label.right) / 2).value,
            ((symbol.left + field.right) / 2).value,
            TOLERANCE_DP,
        )
    }

    @Test
    fun theAmountFieldHasTheDesignWidth() {
        show(emptyForm.copy(amount = "5"))

        val field = amountField().getUnclippedBoundsInRoot()

        assertEquals(AMOUNT_FIELD_WIDTH_DP, (field.right - field.left).value, TOLERANCE_DP)
    }

    @Test
    fun theCurrencySitsOnTheAmountBaseline() {
        show(emptyForm.copy(amount = "35.90"))

        val symbol = composeRule.onNodeWithText(CURRENCY)
        val field = amountField()
        val symbolBaseline = symbol.getUnclippedBoundsInRoot().top + symbol.getAlignmentLinePosition(FirstBaseline)
        val amountBaseline = field.getUnclippedBoundsInRoot().top + field.getAlignmentLinePosition(FirstBaseline)

        assertEquals(amountBaseline.value, symbolBaseline.value, TOLERANCE_DP)
    }

    @Test
    fun anAmountErrorIsShown() {
        show(emptyForm.copy(amount = "0", amountErrorRes = R.string.expense_form_error_amount_zero))

        composeRule.onNodeWithText("Ingresa un monto mayor a cero").assertIsDisplayed()
    }

    @Test
    fun tappingACategoryReportsIt() {
        show(emptyForm)

        composeRule.onNodeWithText("Transporte").performClick()

        assertEquals(listOf(AddExpenseAction.CategorySelected(Category.TRANSPORT)), actions)
    }

    @Test
    fun theChosenCategoryIsSelected() {
        show(emptyForm.copy(category = Category.HEALTH))

        composeRule.onNodeWithText("Salud").assertIsSelected()
    }

    @Test
    fun tappingAPaymentMethodReportsIt() {
        show(emptyForm)

        composeRule.onNodeWithText("Yape / Plin").performClick()

        assertEquals(listOf(AddExpenseAction.PaymentMethodSelected(PaymentMethod.MOBILE_WALLET)), actions)
    }

    @Test
    fun todayIsShownAsToday() {
        show(emptyForm)

        composeRule.onNodeWithText("Hoy", substring = true).assertIsDisplayed()
    }

    @Test
    fun tappingTheDateReportsIt() {
        show(emptyForm)

        composeRule.onNodeWithText("Fecha").performClick()

        assertEquals(listOf(AddExpenseAction.DateClicked), actions)
    }

    @Test
    fun cancellingTheDatePickerReportsIt() {
        show(emptyForm.copy(isDatePickerVisible = true))

        composeRule.onNodeWithText("Cancelar").performClick()

        assertEquals(listOf(AddExpenseAction.DatePickerDismissed), actions)
    }

    @Test
    fun confirmingTheDatePickerReportsTheSelectedDate() {
        show(emptyForm.copy(date = today.minusDays(2), isDateToday = false, isDatePickerVisible = true))

        composeRule.onNodeWithText("Aceptar").performClick()

        assertEquals(listOf(AddExpenseAction.DateSelected(today.minusDays(2))), actions)
    }

    @Test
    fun typingANoteReportsIt() {
        show(emptyForm)

        composeRule.onNode(hasSetTextAction() and hasContentDescription(NOTE)).performTextInput("Taxi")

        assertEquals(listOf(AddExpenseAction.NoteChanged("Taxi")), actions)
    }

    @Test
    fun saveIsDisabledWhileTheFormIsIncomplete() {
        show(emptyForm)

        composeRule.onNodeWithText(SAVE).assertIsNotEnabled()
    }

    @Test
    fun tappingSaveReportsIt() {
        show(emptyForm.copy(amount = "35.90", category = Category.FOOD))

        composeRule.onNodeWithText(SAVE).performClick()

        assertEquals(listOf(AddExpenseAction.SaveClicked), actions)
    }

    @Test
    fun tappingBackReportsIt() {
        show(emptyForm)

        composeRule.onNodeWithContentDescription("Volver").performClick()

        assertEquals(listOf(AddExpenseAction.BackClicked), actions)
    }

    @Test
    fun theTitleIsAHeading() {
        show(emptyForm)

        composeRule.onNode(hasText("Nuevo gasto") and isHeading()).assertIsDisplayed()
    }

    private fun amountField() = composeRule.onNode(hasSetTextAction() and hasContentDescription(AMOUNT))

    @Test
    fun theFormRowLabelsUseTheSecondarySize() {
        show(emptyForm)

        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("Fecha"))
        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("Nota"))
    }

    private fun fontSizeOf(text: String): TextUnit {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.first().layoutInput.style.fontSize
    }

    private fun show(uiState: AddExpenseUiState) {
        composeRule.setContent {
            CoinflowTheme {
                AddExpenseScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }

    private companion object {
        val SECONDARY_TEXT_SIZE = 13.sp
        const val AMOUNT = "Monto"
        const val CURRENCY = "S/"
        const val AMOUNT_FIELD_WIDTH_DP = 170f
        const val TOLERANCE_DP = 1f
        const val NOTE = "Nota"
        const val SAVE = "Guardar gasto"
    }
}
