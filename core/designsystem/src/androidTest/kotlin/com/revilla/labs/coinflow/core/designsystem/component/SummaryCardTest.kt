package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SummaryCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theAmountsAndLabelsAreShown() {
        showCard(progress = 0.73f)

        listOf(
            "Gastado este mes",
            "S/ 2,184.50",
            "de S/ 3,000.00 presupuestados",
            "Te quedan S/ 815.50",
            "Quedan 8 días",
        ).forEach { text -> composeRule.onNodeWithText(text).assertIsDisplayed() }
    }

    @Test
    fun theProgressReflectsTheBudgetUsage() {
        showCard(progress = 0.73f)

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 0.73f, range = 0f..1f)))
            .assertExists()
    }

    @Test
    fun progressAboveTheBudgetIsShownAsFull() {
        showCard(progress = 1.2f)

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 1f, range = 0f..1f)))
            .assertExists()
    }

    @Test
    fun theSecondaryTextsUseTheSecondarySize() {
        showCard(progress = 0.73f)

        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("Gastado este mes"))
        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("de S/ 3,000.00 presupuestados"))
        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("Te quedan S/ 815.50"))
        assertEquals(SECONDARY_TEXT_SIZE, fontSizeOf("Quedan 8 días"))
    }

    private fun fontSizeOf(text: String): TextUnit {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.first().layoutInput.style.fontSize
    }

    private fun showCard(progress: Float) {
        composeRule.setContent {
            CoinflowTheme {
                SummaryCard(
                    title = "Gastado este mes",
                    amount = "S/ 2,184.50",
                    budgetDescription = "de S/ 3,000.00 presupuestados",
                    progress = progress,
                    remaining = "Te quedan S/ 815.50",
                    daysLeft = "Quedan 8 días",
                )
            }
        }
    }

    private companion object {
        val SECONDARY_TEXT_SIZE = 13.sp
    }
}
