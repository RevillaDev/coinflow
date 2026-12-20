package com.revilla.labs.coinflow.feature.settings.impl.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpensesSummary
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<SettingsAction>()

    private val settings = SettingsUiState(
        recurringExpenses = RecurringExpensesSummary(activeCount = 2, monthlyTotal = Money(124_490)),
        isLoading = false,
    )

    @Test
    fun theTitleIsAHeading() {
        show(settings)

        composeRule.onNode(hasText("Ajustes") and isHeading()).assertIsDisplayed()
    }

    @Test
    fun theRecurringExpensesRowShowsHowManyAndTheirMonthlyTotal() {
        show(settings)

        composeRule.onNodeWithText("Gastos fijos").assertIsDisplayed()
        composeRule.onNodeWithText("2 activos · S/ 1,244.90 al mes").assertIsDisplayed()
    }

    @Test
    fun oneActiveRecurringExpenseIsSingular() {
        show(settings.copy(recurringExpenses = RecurringExpensesSummary(activeCount = 1, monthlyTotal = Money(4_490))))

        composeRule.onNodeWithText("1 activo · S/ 44.90 al mes").assertIsDisplayed()
    }

    @Test
    fun withoutRecurringExpensesTheRowSaysSo() {
        show(settings.copy(recurringExpenses = RecurringExpensesSummary(activeCount = 0, monthlyTotal = Money.ZERO)))

        composeRule.onNodeWithText("Aún no tienes gastos fijos").assertIsDisplayed()
    }

    @Test
    fun tappingRecurringExpensesReportsIt() {
        show(settings)

        composeRule.onNodeWithText("Gastos fijos").performClick()

        assertEquals(listOf(SettingsAction.RecurringExpensesClicked), actions)
    }

    @Test
    fun tappingBackReportsIt() {
        show(settings)

        composeRule.onNodeWithContentDescription("Volver").performClick()

        assertEquals(listOf(SettingsAction.BackClicked), actions)
    }

    @Test
    fun thePrivacyNoteIsShown() {
        show(settings)

        composeRule.onNodeWithText("Tus datos solo viven en este teléfono. Coinflow no los sube a ningún servidor.")
            .assertIsDisplayed()
    }

    private fun show(uiState: SettingsUiState) {
        composeRule.setContent {
            CoinflowTheme {
                SettingsScreen(uiState = uiState, onAction = { action -> actions += action })
            }
        }
    }
}
