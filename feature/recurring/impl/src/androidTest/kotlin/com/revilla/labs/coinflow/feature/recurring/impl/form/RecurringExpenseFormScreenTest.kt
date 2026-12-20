package com.revilla.labs.coinflow.feature.recurring.impl.form

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.feature.recurring.impl.R
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecurringExpenseFormScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<RecurringExpenseFormAction>()

    private val newForm = RecurringExpenseFormUiState(
        dayOfMonth = 10,
        nextChargeDate = LocalDate.of(2026, 12, 10),
        isLoading = false,
    )

    private val filled = newForm.copy(
        amount = "44.90",
        category = Category.LEISURE,
        name = "Streaming",
        paymentMethod = PaymentMethod.CARD,
    )

    private val editing = filled.copy(isEditing = true)

    @Test
    fun aNewFormHasItsTitle() {
        show(newForm)

        composeRule.onNode(hasText("Nuevo gasto fijo") and isHeading()).assertIsDisplayed()
    }

    @Test
    fun typingTheAmountReportsIt() {
        show(newForm)

        composeRule.onNode(hasSetTextAction() and hasContentDescription("Monto")).performTextInput("44.9")

        assertEquals(listOf(RecurringExpenseFormAction.AmountChanged("44.9")), actions)
    }

    @Test
    fun anAmountErrorIsShown() {
        show(filled.copy(amountErrorRes = R.string.recurring_form_error_amount_zero))

        composeRule.onNodeWithText("Ingresa un monto mayor a cero").assertIsDisplayed()
    }

    @Test
    fun tappingACategoryReportsIt() {
        show(newForm)

        composeRule.onNodeWithText("Comida").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.CategorySelected(Category.FOOD)), actions)
    }

    @Test
    fun theChosenCategoryIsSelected() {
        show(filled)

        composeRule.onNodeWithText("Ocio").assertIsSelected()
    }

    @Test
    fun typingTheNameReportsIt() {
        show(newForm)

        composeRule.onNode(hasSetTextAction() and hasContentDescription("Nombre")).performTextInput("Streaming")

        assertEquals(listOf(RecurringExpenseFormAction.NameChanged("Streaming")), actions)
    }

    @Test
    fun theDayRowShowsTheDayAndOpensThePicker() {
        show(newForm)

        composeRule.onNodeWithText("Día 10").assertIsDisplayed()
        composeRule.onNodeWithText("Cada mes").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.DayClicked), actions)
    }

    @Test
    fun choosingADayInThePickerReportsIt() {
        show(newForm.copy(isDayPickerVisible = true))

        composeRule.onNodeWithText("Día de cobro").assertIsDisplayed()
        composeRule.onNodeWithText("15").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.DaySelected(15)), actions)
    }

    @Test
    fun cancellingThePickerReportsIt() {
        show(newForm.copy(isDayPickerVisible = true))

        composeRule.onNodeWithText("Cancelar").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.DayPickerDismissed), actions)
    }

    @Test
    fun choosingAPaymentMethodReportsIt() {
        show(filled)

        composeRule.onNodeWithText("Tarjeta").assertIsDisplayed()
        composeRule.onNodeWithText("Pago").performClick()
        composeRule.onNodeWithText("Yape / Plin").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.PaymentMethodSelected(PaymentMethod.MOBILE_WALLET)), actions)
    }

    @Test
    fun aNewFormExplainsItsFirstCharge() {
        show(newForm)

        composeRule.onNodeWithText(
            "El primer cobro será el 10 dic 2026 y luego se registrará solo cada mes. " +
                "Si un mes no tiene ese día, se usa el último día del mes.",
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun savingIsDisabledUntilTheFormIsComplete() {
        show(newForm)

        composeRule.onNodeWithText("Guardar gasto fijo").assertIsNotEnabled()
    }

    @Test
    fun tappingSaveReportsIt() {
        show(filled)

        composeRule.onNodeWithText("Guardar gasto fijo").assertIsEnabled().performClick()

        assertEquals(listOf(RecurringExpenseFormAction.SaveClicked), actions)
    }

    @Test
    fun aNewFormCannotBePausedOrDeleted() {
        show(filled)

        composeRule.onNodeWithText("Pausar").assertDoesNotExist()
        composeRule.onNodeWithText("Eliminar").assertDoesNotExist()
    }

    @Test
    fun anEditShowsItsTitleNextChargeAndSaveChanges() {
        show(editing)

        composeRule.onNode(hasText("Editar gasto fijo") and isHeading()).assertIsDisplayed()
        composeRule.onNodeWithText(
            "El próximo cobro será el 10 dic 2026. Si un mes no tiene ese día, se usa el último día del mes.",
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Guardar cambios").assertIsDisplayed()
    }

    @Test
    fun tappingPauseReportsIt() {
        show(editing)

        composeRule.onNodeWithText("Pausar").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.PauseClicked), actions)
    }

    @Test
    fun aPausedOneSaysSoAndCanBeResumed() {
        show(editing.copy(isPaused = true))

        composeRule.onNodeWithText("Está pausado: no se registra ningún cobro hasta que lo reanudes.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Reanudar").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.ResumeClicked), actions)
    }

    @Test
    fun tappingDeleteReportsIt() {
        show(editing)

        composeRule.onNodeWithText("Eliminar").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.DeleteClicked), actions)
    }

    @Test
    fun confirmingTheDeleteReportsIt() {
        show(editing.copy(isDeleteConfirmationVisible = true))

        composeRule.onNodeWithText("¿Eliminar este gasto fijo?").assertIsDisplayed()
        composeRule.onNode(hasText("Eliminar") and hasAnyAncestor(isDialog())).performClick()

        assertEquals(listOf(RecurringExpenseFormAction.DeleteConfirmed), actions)
    }

    @Test
    fun cancellingTheDeleteReportsIt() {
        show(editing.copy(isDeleteConfirmationVisible = true))

        composeRule.onNode(hasText("Cancelar") and hasAnyAncestor(isDialog())).performClick()

        assertEquals(listOf(RecurringExpenseFormAction.DeleteDismissed), actions)
    }

    @Test
    fun tappingBackReportsIt() {
        show(newForm)

        composeRule.onNodeWithContentDescription("Volver").performClick()

        assertEquals(listOf(RecurringExpenseFormAction.BackClicked), actions)
    }

    private fun show(uiState: RecurringExpenseFormUiState) {
        composeRule.setContent {
            CoinflowTheme {
                RecurringExpenseFormScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }
}
