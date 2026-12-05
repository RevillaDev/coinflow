package com.revilla.labs.coinflow.core.ui.component

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import org.junit.Rule
import org.junit.Test

class AmountTextTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theFormattedAmountIsShown() {
        showAmount(Money(218_450))

        composeRule.onNodeWithText("S/ 2,184.50").assertIsDisplayed()
    }

    @Test
    fun screenReadersHearTheAmountInSoles() {
        showAmount(Money(218_450))

        composeRule.onNodeWithText("S/ 2,184.50").assertContentDescriptionEquals("2,184.50 soles")
    }

    @Test
    fun screenReadersHearNegativeAmountsAsMinus() {
        showAmount(Money(-1_200))

        composeRule.onNodeWithText("\u2212S/ 12.00").assertContentDescriptionEquals("menos 12.00 soles")
    }

    private fun showAmount(amount: Money) {
        composeRule.setContent {
            CoinflowTheme {
                AmountText(amount = amount)
            }
        }
    }
}
