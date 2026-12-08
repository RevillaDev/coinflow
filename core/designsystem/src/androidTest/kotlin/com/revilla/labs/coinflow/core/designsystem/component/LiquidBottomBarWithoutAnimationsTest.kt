package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class LiquidBottomBarWithoutAnimationsTest {

    @get:Rule
    val composeRule = createComposeRule(effectContext = AnimationsRemoved)

    private val emptyIcon = ImageVector.Builder(
        name = "Empty",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).build()

    private var isMenuExpanded by mutableStateOf(true)

    @Test
    fun closingTheMenuHidesTheQuickActionsAtOnce() {
        showBar()
        composeRule.onNodeWithText(NEW_EXPENSE).assertIsDisplayed()

        composeRule.mainClock.autoAdvance = false
        isMenuExpanded = false
        composeRule.mainClock.advanceTimeBy(SHORT_WAIT_MILLIS)

        composeRule.onNodeWithText(NEW_EXPENSE).assertDoesNotExist()
    }

    private fun showBar() {
        composeRule.setContent {
            CoinflowTheme {
                LiquidBottomBar(
                    tabs = listOf(BottomBarItem(value = "home", label = "Inicio", icon = emptyIcon)),
                    selectedTab = "home",
                    onTabSelected = {},
                    quickActions = listOf(BottomBarItem(value = "new_expense", label = NEW_EXPENSE, icon = emptyIcon)),
                    isMenuExpanded = isMenuExpanded,
                    onMenuToggle = {},
                    onQuickActionSelected = {},
                    expandMenuLabel = "Abrir acciones rápidas",
                    collapseMenuLabel = "Cerrar acciones rápidas",
                )
            }
        }
    }

    private object AnimationsRemoved : MotionDurationScale {
        override val scaleFactor: Float = 0f
    }

    private companion object {
        const val NEW_EXPENSE = "Nuevo gasto"
        const val SHORT_WAIT_MILLIS = 100L
    }
}
