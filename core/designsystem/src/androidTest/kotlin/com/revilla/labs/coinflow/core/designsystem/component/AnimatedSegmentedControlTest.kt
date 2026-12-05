package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AnimatedSegmentedControlTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val options = listOf(
        SegmentedOption(value = "cash", label = "Efectivo"),
        SegmentedOption(value = "card", label = "Tarjeta"),
        SegmentedOption(value = "wallet", label = "Yape / Plin"),
    )

    @Test
    fun everyOptionLabelIsShown() {
        showControl(selected = "cash")

        options.forEach { option -> composeRule.onNodeWithText(option.label).assertIsDisplayed() }
    }

    @Test
    fun onlyTheSelectedOptionIsMarkedAsSelected() {
        showControl(selected = "card")

        composeRule.onNodeWithText("Tarjeta").assertIsSelected()
        composeRule.onNodeWithText("Efectivo").assertIsNotSelected()
        composeRule.onNodeWithText("Yape / Plin").assertIsNotSelected()
    }

    @Test
    fun clickingAnOptionReportsItsValue() {
        var reportedValue: String? = null
        showControl(selected = "cash", onSelected = { value -> reportedValue = value })

        composeRule.onNodeWithText("Yape / Plin").performClick()

        assertEquals("wallet", reportedValue)
    }

    private fun showControl(selected: String, onSelected: (String) -> Unit = {}) {
        composeRule.setContent {
            CoinflowTheme {
                AnimatedSegmentedControl(options = options, selected = selected, onSelected = onSelected)
            }
        }
    }
}
