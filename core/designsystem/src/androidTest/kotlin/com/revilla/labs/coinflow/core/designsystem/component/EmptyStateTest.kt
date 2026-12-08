package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EmptyStateTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun showEmptyState() {
        composeRule.setContent {
            CoinflowTheme {
                EmptyState(message = MESSAGE, hint = HINT)
            }
        }
    }

    @Test
    fun theMessageAndTheHintAreShown() {
        composeRule.onNodeWithText(MESSAGE).assertIsDisplayed()
        composeRule.onNodeWithText(HINT).assertIsDisplayed()
    }

    @Test
    fun screenReadersReadTheMessageAndTheHintTogether() {
        composeRule.onNode(hasText(MESSAGE) and hasText(HINT)).assertIsDisplayed()
    }

    private companion object {
        const val MESSAGE = "Aún no hay gastos este mes"
        const val HINT = "Toca + y elige Nuevo gasto para registrar uno."
    }
}
