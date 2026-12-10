package com.revilla.labs.coinflow.feature.budgets.impl.form

import androidx.compose.ui.layout.FirstBaseline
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
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.feature.budgets.impl.R
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BudgetFormScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<BudgetFormAction>()

    private val newBudget = BudgetFormUiState(month = YearMonth.of(2026, 12), isLoading = false)
    private val storedBudget = newBudget.copy(
        isEditing = true,
        scope = BudgetScope.ForCategory(Category.FOOD),
        limit = "400.00",
    )

    @Test
    fun aNewBudgetHasItsTitleTheMonthAndNoDeleteButton() {
        show(newBudget)

        composeRule.onNodeWithText("Nuevo presupuesto").assertIsDisplayed()
        composeRule.onNodeWithText("Presupuesto de diciembre").assertIsDisplayed()
        composeRule.onNodeWithText("Eliminar presupuesto").assertDoesNotExist()
    }

    @Test
    fun anEditedBudgetHasItsTitleAndADeleteButton() {
        show(storedBudget)

        composeRule.onNodeWithText("Editar presupuesto").assertIsDisplayed()
        composeRule.onNodeWithText("400.00").assertIsDisplayed()
        composeRule.onNodeWithText("Eliminar presupuesto").assertIsDisplayed()
    }

    @Test
    fun theLimitRowIsCenteredInItsCard() {
        show(storedBudget)

        val label = composeRule.onNodeWithText(LIMIT).getUnclippedBoundsInRoot()
        val symbol = composeRule.onNodeWithText(CURRENCY).getUnclippedBoundsInRoot()
        val field = limitField().getUnclippedBoundsInRoot()

        assertEquals(
            ((label.left + label.right) / 2).value,
            ((symbol.left + field.right) / 2).value,
            TOLERANCE_DP,
        )
    }

    @Test
    fun theLimitFieldHasTheAmountCardWidth() {
        show(storedBudget.copy(limit = "5"))

        val field = limitField().getUnclippedBoundsInRoot()

        assertEquals(LIMIT_FIELD_WIDTH_DP, (field.right - field.left).value, TOLERANCE_DP)
    }

    @Test
    fun theCurrencySitsOnTheLimitBaseline() {
        show(storedBudget)

        val symbol = composeRule.onNodeWithText(CURRENCY)
        val field = limitField()
        val symbolBaseline = symbol.getUnclippedBoundsInRoot().top + symbol.getAlignmentLinePosition(FirstBaseline)
        val limitBaseline = field.getUnclippedBoundsInRoot().top + field.getAlignmentLinePosition(FirstBaseline)

        assertEquals(limitBaseline.value, symbolBaseline.value, TOLERANCE_DP)
    }

    @Test
    fun typingALimitReportsIt() {
        show(newBudget)

        composeRule.onNode(hasSetTextAction() and hasContentDescription("Límite del mes")).performTextInput("400")

        assertEquals(listOf(BudgetFormAction.LimitChanged("400")), actions)
    }

    @Test
    fun tappingACategoryReportsIt() {
        show(newBudget)

        composeRule.onNodeWithText("Comida").performScrollTo().performClick()

        assertEquals(listOf(BudgetFormAction.ScopeSelected(BudgetScope.ForCategory(Category.FOOD))), actions)
    }

    @Test
    fun tappingGeneralReportsTheOverallScope() {
        show(storedBudget)

        composeRule.onNodeWithText("General").performScrollTo().performClick()

        assertEquals(listOf(BudgetFormAction.ScopeSelected(BudgetScope.Overall)), actions)
    }

    @Test
    fun theChosenScopeIsSelected() {
        show(storedBudget)

        composeRule.onNodeWithText("Comida").assertIsSelected()
    }

    @Test
    fun aLimitErrorIsShown() {
        show(newBudget.copy(limit = "0", limitErrorRes = R.string.budget_form_error_limit_zero))

        composeRule.onNodeWithText("Ingresa un límite mayor a cero").assertIsDisplayed()
    }

    @Test
    fun saveIsDisabledWithoutALimit() {
        show(newBudget)

        composeRule.onNodeWithText("Guardar presupuesto").assertIsNotEnabled()
    }

    @Test
    fun tappingSaveReportsIt() {
        show(storedBudget)

        composeRule.onNodeWithText("Guardar presupuesto").performClick()

        assertEquals(listOf(BudgetFormAction.SaveClicked), actions)
    }

    @Test
    fun tappingDeleteReportsIt() {
        show(storedBudget)

        composeRule.onNodeWithText("Eliminar presupuesto").performClick()

        assertEquals(listOf(BudgetFormAction.DeleteClicked), actions)
    }

    @Test
    fun theDeleteConfirmationReportsConfirmAndCancel() {
        show(storedBudget.copy(isDeleteConfirmationVisible = true))

        composeRule.onNodeWithText("¿Eliminar este presupuesto?").assertIsDisplayed()
        composeRule.onNodeWithText("Eliminar").performClick()
        composeRule.onNodeWithText("Cancelar").performClick()

        assertEquals(listOf(BudgetFormAction.DeleteConfirmed, BudgetFormAction.DeleteDismissed), actions)
    }

    @Test
    fun tappingBackReportsIt() {
        show(newBudget)

        composeRule.onNodeWithContentDescription("Volver").performClick()

        assertEquals(listOf(BudgetFormAction.BackClicked), actions)
    }

    @Test
    fun theTitleIsAHeading() {
        show(newBudget)

        composeRule.onNode(hasText("Nuevo presupuesto") and isHeading()).assertIsDisplayed()
    }

    private fun limitField() = composeRule.onNode(hasSetTextAction() and hasContentDescription(LIMIT))

    private fun show(uiState: BudgetFormUiState) {
        composeRule.setContent {
            CoinflowTheme {
                BudgetFormScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }

    private companion object {
        const val LIMIT = "Límite del mes"
        const val CURRENCY = "S/"
        const val LIMIT_FIELD_WIDTH_DP = 170f
        const val TOLERANCE_DP = 1f
    }
}
