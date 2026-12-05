package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CategoryChipTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val emptyIcon = ImageVector.Builder(
        name = "Empty",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).build()

    @Test
    fun theLabelIsShown() {
        showChip(selected = false)

        composeRule.onNodeWithText("Comida").assertIsDisplayed()
    }

    @Test
    fun aSelectedChipIsMarkedAsSelected() {
        showChip(selected = true)

        composeRule.onNodeWithText("Comida").assertIsSelected()
    }

    @Test
    fun anUnselectedChipIsNotMarkedAsSelected() {
        showChip(selected = false)

        composeRule.onNodeWithText("Comida").assertIsNotSelected()
    }

    @Test
    fun clickingTheChipReportsTheClick() {
        var clicks = 0
        showChip(selected = false, onClick = { clicks++ })

        composeRule.onNodeWithText("Comida").performClick()

        assertEquals(1, clicks)
    }

    private fun showChip(selected: Boolean, onClick: () -> Unit = {}) {
        composeRule.setContent {
            CoinflowTheme {
                CategoryChip(
                    label = "Comida",
                    icon = emptyIcon,
                    colors = CoinflowTheme.extendedColors.categories.food,
                    selected = selected,
                    onClick = onClick,
                )
            }
        }
    }
}
